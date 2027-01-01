package com.bolsin;

import com.bolsin.service.BillOccurrenceScheduler;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AppDeControleFincanceiroApplicationTests {

	@TestConfiguration
	static class Banco {
		@Bean
		@ServiceConnection
		PostgreSQLContainer postgres() {
			return new PostgreSQLContainer("postgres:17-alpine");
		}
	}

	private static final HttpClient HTTP = HttpClient.newHttpClient();
	private static final String PIX = "{\"paymentMethod\":\"PIX\"}";

	@Value("${local.server.port}")
	int porta;
	@Autowired
	JdbcTemplate jdbc;
	@Autowired
	BillOccurrenceScheduler scheduler;

	String token;
	int categoria;

	@BeforeEach
	void usuarioComCategoria() {
		token = novoUsuario();
		categoria = id(chamar("POST", "/categories", "{\"nome\":\"Casa\",\"cor\":\"#FF5733\"}", token), 201);
	}

	@Test
	void semTokenOuComTokenInvalidoRetorna401() {
		assertThat(chamar("GET", "/users/me", null, null).statusCode()).isEqualTo(401);
		assertThat(chamar("GET", "/users/me", null, "abc.def.ghi").statusCode()).isEqualTo(401);
	}

	@Test
	void cadastroLoginERenda() {
		String email = UUID.randomUUID() + "@teste.com";
		assertThat(registrar(email, "1000").statusCode()).isEqualTo(201);
		assertThat(registrar(email.toUpperCase(), "1000").statusCode()).isEqualTo(409);
		assertThat(registrar("x" + email, "null").statusCode()).isEqualTo(400);
		assertThat(chamar("POST", "/auth/login", "{\"email\":\"" + email + "\",\"senha\":\"errada123\"}", null).statusCode())
				.isEqualTo(401);

		HttpResponse<String> renda = chamar("PATCH", "/users/me/renda", "{\"renda\":2500.50}", token);
		assertThat(renda.statusCode()).isEqualTo(200);
		assertThat(renda.body()).doesNotContain("senha");
		HttpResponse<String> me = chamar("GET", "/users/me", null, token);
		assertThat(JsonPath.<Double>read(me.body(), "$.renda")).isEqualTo(2500.50);
	}

	@Test
	void muitasSenhasErradasRetornam429() {
		String corpo = "{\"email\":\"" + UUID.randomUUID() + "@teste.com\",\"senha\":\"errada123\"}";
		for (int i = 0; i < 10; i++) {
			assertThat(chamar("POST", "/auth/login", corpo, null).statusCode()).isEqualTo(401);
		}
		assertThat(chamar("POST", "/auth/login", corpo, null).statusCode()).isEqualTo(429);
	}

	@Test
	void recursoDeOutroUsuarioRetorna404() {
		int conta = criarConta();
		int ocorrencia = ocorrenciaPendente();
		int despesa = id(chamar("POST", "/expenses", despesa(categoria, "2027-01-10"), token), 201);
		String outro = novoUsuario();

		assertThat(chamar("GET", "/bills/" + conta, null, outro).statusCode()).isEqualTo(404);
		assertThat(chamar("DELETE", "/bills/" + conta, null, outro).statusCode()).isEqualTo(404);
		assertThat(chamar("POST", "/bill-occurrences/" + ocorrencia + "/pagar", PIX, outro).statusCode()).isEqualTo(404);
		assertThat(chamar("DELETE", "/expenses/" + despesa, null, outro).statusCode()).isEqualTo(404);
		assertThat(chamar("DELETE", "/categories/" + categoria, null, outro).statusCode()).isEqualTo(404);
		assertThat(chamar("POST", "/expenses", despesa(categoria, "2027-01-10"), outro).statusCode()).isEqualTo(404);
		assertThat(chamar("POST", "/bills", conta("MENSAL"), outro).statusCode()).isEqualTo(404);
	}

	@Test
	void categoriaDuplicadaOuEmUsoRetorna409() {
		assertThat(chamar("POST", "/categories", "{\"nome\":\"Casa\"}", token).statusCode()).isEqualTo(409);
		criarConta();
		assertThat(chamar("DELETE", "/categories/" + categoria, null, token).statusCode()).isEqualTo(409);
	}

	@Test
	void despesasFiltradasPorPeriodo() {
		int despesa = id(chamar("POST", "/expenses", despesa(categoria, "2027-01-31"), token), 201);
		id(chamar("POST", "/expenses", despesa(categoria, "2027-02-01"), token), 201);

		String janeiro = chamar("GET", "/expenses?inicio=2027-01-01&fim=2027-01-31", null, token).body();
		assertThat(JsonPath.<List<Integer>>read(janeiro, "$[*].id")).containsExactly(despesa);
		assertThat(chamar("GET", "/expenses?inicio=2027-02-01&fim=2027-01-01", null, token).statusCode()).isEqualTo(400);

		assertThat(chamar("PUT", "/expenses/" + despesa, despesa(categoria, "2027-03-01"), token).statusCode()).isEqualTo(200);
		assertThat(chamar("GET", "/expenses?inicio=2027-01-01&fim=2027-01-31", null, token).body()).isEqualTo("[]");
	}

	@Test
	void contaSoAceitaMensal() {
		assertThat(chamar("POST", "/bills", conta("SEMANAL"), token).statusCode()).isEqualTo(400);
		assertThat(chamar("POST", "/bills", "{\"nome\":\"x\"}", token).statusCode()).isEqualTo(400);
	}

	@Test
	void cronNaoDuplicaOcorrencia() {
		int conta = criarConta();
		scheduler.gerarOcorrencias();
		assertThat(ocorrencias(conta)).isEqualTo(1);

		jdbc.update("delete from bill_occurrence where bill_id = ?", conta);
		chamar("PATCH", "/bills/" + conta + "/inativar", null, token);
		scheduler.gerarOcorrencias();
		assertThat(ocorrencias(conta)).isZero();

		chamar("PATCH", "/bills/" + conta + "/ativar", null, token);
		assertThat(ocorrencias(conta)).isEqualTo(1);
	}

	@Test
	void atrasadaPagamentoEEstorno() {
		int conta = criarConta();
		int ocorrencia = ocorrenciaPendente();
		jdbc.update("update bill_occurrence set due_date = '2020-01-01' where id = ?", ocorrencia);
		String pendentes = chamar("GET", "/bill-occurrences/pendentes", null, token).body();
		assertThat(JsonPath.<Boolean>read(pendentes, "$[0].atrasada")).isTrue();

		HttpResponse<String> paga = chamar("POST", "/bill-occurrences/" + ocorrencia + "/pagar", PIX, token);
		assertThat(paga.statusCode()).isEqualTo(200);
		assertThat(JsonPath.<String>read(paga.body(), "$.status")).isEqualTo("PAGA");
		assertThat(JsonPath.<Boolean>read(paga.body(), "$.atrasada")).isFalse();
		assertThat(chamar("POST", "/bill-occurrences/" + ocorrencia + "/pagar", PIX, token).statusCode()).isEqualTo(409);
		assertThat(chamar("DELETE", "/bills/" + conta, null, token).statusCode()).isEqualTo(409);

		Long despesa = jdbc.queryForObject("select id from expense where bill_occurrence_id = ?", Long.class, ocorrencia);
		assertThat(chamar("DELETE", "/expenses/" + despesa, null, token).statusCode()).isEqualTo(204);
		assertThat(ocorrenciaPendente()).isEqualTo(ocorrencia);
		assertThat(chamar("DELETE", "/bills/" + conta, null, token).statusCode()).isEqualTo(204);
	}

	@Test
	void pagamentosSimultaneosGeramUmaDespesa() {
		criarConta();
		int ocorrencia = ocorrenciaPendente();
		List<CompletableFuture<Integer>> chamadas = IntStream.range(0, 8)
				.mapToObj(i -> CompletableFuture.supplyAsync(
						() -> chamar("POST", "/bill-occurrences/" + ocorrencia + "/pagar", PIX, token).statusCode()))
				.toList();
		List<Integer> status = chamadas.stream().map(CompletableFuture::join).toList();

		assertThat(status).containsOnly(200, 409).containsOnlyOnce(200);
		assertThat(jdbc.queryForObject("select count(*) from expense where bill_occurrence_id = ?", Integer.class, ocorrencia))
				.isEqualTo(1);
	}

	@Test
	void dashboardDoMes() {
		YearMonth mes = YearMonth.now(ZoneId.of("America/Sao_Paulo"));
		int lazer = id(chamar("POST", "/categories", "{\"nome\":\"Lazer\"}", token), 201);
		id(chamar("POST", "/expenses", despesa(categoria, mes.atDay(1).toString()), token), 201);
		id(chamar("POST", "/expenses", despesa(categoria, mes.atEndOfMonth().toString()), token), 201);
		id(chamar("POST", "/expenses", despesa(lazer, mes.atDay(1).toString()), token), 201);
		id(chamar("POST", "/expenses", despesa(lazer, mes.minusMonths(1).atEndOfMonth().toString()), token), 201);
		id(chamar("POST", "/expenses", despesa(lazer, mes.plusMonths(1).atDay(1).toString()), token), 201);
		criarConta();

		// renda 3000; gasto 150; pendente 900; mês anterior 50
		String antes = chamar("GET", "/dashboard", null, token).body();
		assertThat(JsonPath.<String>read(antes, "$.mes")).isEqualTo(mes.toString());
		assertThat(numero(antes, "$.totalGasto")).isEqualTo(150);
		assertThat(numero(antes, "$.totalPendente")).isEqualTo(900);
		assertThat(numero(antes, "$.saldo")).isEqualTo(2850);
		assertThat(numero(antes, "$.percentualComprometido")).isEqualTo(35);
		assertThat(numero(antes, "$.totalGastoMesAnterior")).isEqualTo(50);
		assertThat(numero(antes, "$.variacaoPercentual")).isEqualTo(200);
		assertThat(JsonPath.<List<Integer>>read(antes, "$.gastosPorCategoria[*].categoryId")).containsExactly(categoria, lazer);
		assertThat(numero(antes, "$.gastosPorCategoria[0].total")).isEqualTo(100);

		// Pagar move o valor de pendente para gasto: o comprometido não muda
		chamar("POST", "/bill-occurrences/" + ocorrenciaPendente() + "/pagar", PIX, token);
		String depois = chamar("GET", "/dashboard?mes=" + mes, null, token).body();
		assertThat(numero(depois, "$.totalPendente")).isZero();
		assertThat(numero(depois, "$.saldo")).isEqualTo(1950);
		assertThat(numero(depois, "$.percentualComprometido")).isEqualTo(35);
	}

	@Test
	void dashboardSemDadosESemRenda() {
		chamar("PATCH", "/users/me/renda", "{\"renda\":0}", token);
		HttpResponse<String> vazio = chamar("GET", "/dashboard?mes=2020-01", null, token);
		assertThat(vazio.statusCode()).as(vazio.body()).isEqualTo(200);
		assertThat(JsonPath.<Object>read(vazio.body(), "$.percentualComprometido")).isNull();
		assertThat(JsonPath.<Object>read(vazio.body(), "$.variacaoPercentual")).isNull();
		assertThat(JsonPath.<List<Object>>read(vazio.body(), "$.gastosPorCategoria")).isEmpty();
		assertThat(chamar("GET", "/dashboard?mes=janeiro", null, token).statusCode()).isEqualTo(400);
		assertThat(chamar("GET", "/dashboard", null, null).statusCode()).isEqualTo(401);
	}

	@Test
	void lembretesRespeitamAntecedencia() {
		LocalDate hoje = LocalDate.now(ZoneId.of("America/Sao_Paulo"));
		int conta = criarConta();
		int ocorrencia = ocorrenciaPendente();
		String sql = "update bill_occurrence set due_date = ? where id = ?";

		jdbc.update(sql, hoje.plusDays(3), ocorrencia);
		assertThat(lembretes(token)).contains(ocorrencia);
		jdbc.update(sql, hoje.plusDays(4), ocorrencia);
		assertThat(lembretes(token)).doesNotContain(ocorrencia);
		assertThat(antecedencia(4).statusCode()).isEqualTo(200);
		assertThat(lembretes(token)).contains(ocorrencia);
		assertThat(antecedencia(29).statusCode()).isEqualTo(400);
		assertThat(antecedencia(-1).statusCode()).isEqualTo(400);

		jdbc.update(sql, hoje.minusDays(1), ocorrencia);
		String atrasada = chamar("GET", "/notifications", null, token).body();
		assertThat(numero(atrasada, "$[0].diasParaVencer")).isEqualTo(-1);
		assertThat(lembretes(novoUsuario())).isEmpty();

		chamar("PATCH", "/bills/" + conta + "/inativar", null, token);
		assertThat(lembretes(token)).isEmpty();
		chamar("PATCH", "/bills/" + conta + "/ativar", null, token);
		assertThat(lembretes(token)).contains(ocorrencia);
		chamar("POST", "/bill-occurrences/" + ocorrencia + "/pagar", PIX, token);
		assertThat(lembretes(token)).doesNotContain(ocorrencia);
	}

	@Test
	void analisesSubstituemAsDoMesENaoPrendemACategoria() {
		YearMonth mes = YearMonth.now(ZoneId.of("America/Sao_Paulo"));
		id(chamar("POST", "/expenses", despesa(categoria, mes.minusMonths(1).atDay(1).toString()), token), 201);
		id(chamar("POST", "/expenses", despesa(categoria, mes.atDay(1).toString()), token), 201);
		chamar("PATCH", "/users/me/renda", "{\"renda\":10}", token);

		HttpResponse<String> projecao = chamar("GET", "/projections", null, token);
		assertThat(projecao.statusCode()).as(projecao.body()).isEqualTo(200);
		assertThat(numero(projecao.body(), "$.mediaMensal")).isEqualTo(50);

		HttpResponse<String> primeira = chamar("POST", "/analyses/gerar", null, token);
		assertThat(primeira.statusCode()).as(primeira.body()).isEqualTo(200);
		// 50 neste mês contra média de 50/3: aumento vermelho
		assertThat(JsonPath.<List<String>>read(primeira.body(), "$[*].type")).containsExactly("RESUMO_PERIODICO",
				"PADRAO_GASTOS", "COMPARACAO_HISTORICA", "CATEGORIA_AUMENTO", "ALERTA_FINANCEIRO");
		assertThat(JsonPath.<List<String>>read(primeira.body(), "$[?(@.type=='CATEGORIA_AUMENTO')].severity")).containsExactly("VERMELHO");
		assertThat(JsonPath.<List<String>>read(primeira.body(), "$[?(@.type=='RESUMO_PERIODICO')].severity")).containsExactly("VERMELHO");

		jdbc.update("update financial_analysis set created_at = created_at - interval '40 days' where type = 'RESUMO_PERIODICO'");
		chamar("POST", "/analyses/gerar", null, token);
		String lista = chamar("GET", "/analyses", null, token).body();
		assertThat(JsonPath.<List<Integer>>read(lista, "$[*].id")).hasSize(6);
		assertThat(chamar("GET", "/analyses", null, novoUsuario()).body()).isEqualTo("[]");

		jdbc.update("delete from expense where category_id = ?", categoria);
		assertThat(chamar("DELETE", "/categories/" + categoria, null, token).statusCode()).isEqualTo(204);
		assertThat(chamar("GET", "/analyses", null, token).statusCode()).isEqualTo(200);
	}

	@Test
	void corsSoAceitaAOrigemConfigurada() {
		assertThat(preflight("http://front.test")).isEqualTo(200);
		assertThat(preflight("http://outro.test")).isEqualTo(403);
	}

	@Test
	void swaggerPublicoSemExporUserId() {
		HttpResponse<String> docs = chamar("GET", "/v3/api-docs", null, null);
		assertThat(docs.statusCode()).isEqualTo(200);
		assertThat(docs.body()).contains("/bill-occurrences/{id}/pagar").doesNotContain("userId");
	}

	private String novoUsuario() {
		String email = UUID.randomUUID() + "@teste.com";
		assertThat(registrar(email, "3000").statusCode()).isEqualTo(201);
		HttpResponse<String> login = chamar("POST", "/auth/login",
				"{\"email\":\"" + email + "\",\"senha\":\"senha-teste\"}", null);
		return JsonPath.read(login.body(), "$.token");
	}

	private HttpResponse<String> registrar(String email, String renda) {
		return chamar("POST", "/auth/register",
				"{\"nome\":\"Ana\",\"email\":\"" + email + "\",\"senha\":\"senha-teste\",\"renda\":" + renda + "}", null);
	}

	// Dia 31 sempre cai hoje ou depois, então o teste não depende da data em que roda
	private String conta(String periodicidade) {
		return "{\"nome\":\"Aluguel\",\"valor\":900.00,\"categoryId\":" + categoria
				+ ",\"diaVencimento\":31,\"periodicidade\":\"" + periodicidade + "\"}";
	}

	private int criarConta() {
		return id(chamar("POST", "/bills", conta("MENSAL"), token), 201);
	}

	private static String despesa(int categoria, String data) {
		return "{\"amount\":50.00,\"description\":\"Mercado\",\"categoryId\":" + categoria
				+ ",\"paymentMethod\":\"PIX\",\"date\":\"" + data + "\"}";
	}

	private int preflight(String origem) {
		try {
			return HTTP.send(HttpRequest.newBuilder(URI.create("http://localhost:" + porta + "/expenses/1"))
					.method("OPTIONS", HttpRequest.BodyPublishers.noBody())
					.header("Origin", origem)
					.header("Access-Control-Request-Method", "DELETE")
					.header("Access-Control-Request-Headers", "authorization")
					.build(), HttpResponse.BodyHandlers.ofString()).statusCode();
		} catch (Exception e) {
			throw new IllegalStateException(e);
		}
	}

	private List<Integer> lembretes(String token) {
		return JsonPath.read(chamar("GET", "/notifications", null, token).body(), "$[*].billOccurrenceId");
	}

	private HttpResponse<String> antecedencia(int dias) {
		return chamar("PATCH", "/notifications/antecedencia", "{\"dias\":" + dias + "}", token);
	}

	private static double numero(String json, String caminho) {
		return JsonPath.<Number>read(json, caminho).doubleValue();
	}

	private int ocorrenciaPendente() {
		return JsonPath.read(chamar("GET", "/bill-occurrences/pendentes", null, token).body(), "$[0].id");
	}

	private int ocorrencias(int conta) {
		return jdbc.queryForObject("select count(*) from bill_occurrence where bill_id = ?", Integer.class, conta);
	}

	private static int id(HttpResponse<String> resposta, int statusEsperado) {
		assertThat(resposta.statusCode()).as(resposta.body()).isEqualTo(statusEsperado);
		return JsonPath.read(resposta.body(), "$.id");
	}

	private HttpResponse<String> chamar(String metodo, String caminho, String corpo, String token) {
		HttpRequest.Builder req = HttpRequest.newBuilder(URI.create("http://localhost:" + porta + caminho))
				.header("Content-Type", "application/json")
				.method(metodo, corpo == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(corpo));
		if (token != null) {
			req.header("Authorization", "Bearer " + token);
		}
		try {
			return HTTP.send(req.build(), HttpResponse.BodyHandlers.ofString());
		} catch (Exception e) {
			throw new IllegalStateException(e);
		}
	}
}
