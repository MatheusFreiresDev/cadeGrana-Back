package com.bolsin.service;

import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.jayway.jsonpath.JsonPath;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

/** Usa um servidor local no lugar da API: nada sai da máquina. */
class ResumoIaServiceTest {

    private HttpServer servidor;
    private ResumoIaService service;
    private int status = 200;
    private String stopReason = "end_turn";
    private String pedido;

    @BeforeEach
    void subir() throws Exception {
        servidor = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        servidor.createContext("/v1/messages", troca -> {
            pedido = new String(troca.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            byte[] corpo = ("{\"id\":\"msg_1\",\"type\":\"message\",\"role\":\"assistant\",\"model\":\"claude-opus-5-6\","
                    + "\"content\":[{\"type\":\"text\",\"text\":\"Tudo certo.\"}],\"stop_reason\":\"" + stopReason + "\","
                    + "\"stop_sequence\":null,\"usage\":{\"input_tokens\":1,\"output_tokens\":1}}").getBytes(StandardCharsets.UTF_8);
            troca.getResponseHeaders().add("Content-Type", "application/json");
            troca.sendResponseHeaders(status, corpo.length);
            troca.getResponseBody().write(corpo);
            troca.close();
        });
        servidor.start();
        service = new ResumoIaService(AnthropicOkHttpClient.builder().apiKey("teste").maxRetries(0)
                .baseUrl("http://127.0.0.1:" + servidor.getAddress().getPort()).build());
    }

    @AfterEach
    void parar() {
        servidor.stop(0);
    }

    @Test
    void devolveOTextoDaResposta() {
        assertThat(service.resumir("Gasto: 10")).contains("Tudo certo.");
        assertThat(JsonPath.<String>read(pedido, "$.model")).isEqualTo("claude-opus-5-6");
        assertThat(pedido).contains("Gasto: 10");
    }

    @Test
    void recusaOuErroCaiNoTextoPadrao() {
        stopReason = "refusal";
        assertThat(service.resumir("x")).isEmpty();
        status = 500;
        assertThat(service.resumir("x")).isEmpty();
    }

    @Test
    void semChaveFicaDesligado() {
        ResumoIaService desligado = new ResumoIaService("");
        assertThat(desligado.ativo()).isFalse();
        assertThat(desligado.resumir("x")).isEmpty();
    }
}
