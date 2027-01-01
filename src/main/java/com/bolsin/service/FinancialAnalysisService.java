package com.bolsin.service;

import com.bolsin.Dto.CategoryTotalDTO;
import com.bolsin.Dto.DashboardResponseDTO;
import com.bolsin.Dto.FinancialAnalysisResponseDTO;
import com.bolsin.Dto.ProjectionResponseDTO;
import com.bolsin.entidades.FinancialAnalysis;
import com.bolsin.entidades.enums.SeverityEnum;
import com.bolsin.entidades.enums.TypeFinancialEnum;
import com.bolsin.repository.CategoryRepository;
import com.bolsin.repository.ExpenseRepository;
import com.bolsin.repository.FinancialAnalysisRepository;
import com.bolsin.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FinancialAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(FinancialAnalysisService.class);
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    private final DashboardService dashboardService;
    private final ProjectionService projectionService;
    private final BillOccurrenceService billOccurrenceService;
    private final ResumoIaService resumoIaService;
    private final ExpenseRepository expenseRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final FinancialAnalysisRepository financialAnalysisRepository;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;

    public List<FinancialAnalysisResponseDTO> listar(Long userId) {
        return financialAnalysisRepository.findByUserIdOrderByIdDesc(userId).stream()
                .map(FinancialAnalysisResponseDTO::from).toList();
    }

    @Scheduled(cron = "0 0 6 * * MON", zone = "America/Sao_Paulo")
    public void gerarParaTodos() {
        for (Long userId : userRepository.findAllIds()) {
            try {
                gerar(userId);
            } catch (RuntimeException e) {
                log.error("Falha ao gerar as análises do usuário {}", userId, e);
            }
        }
    }

    /** Substitui as análises do mês atual e mantém as dos meses anteriores. */
    public List<FinancialAnalysisResponseDTO> gerar(Long userId) {
        LocalDate hoje = LocalDate.now(clock);
        // Cada geração com IA custa dinheiro: no máximo uma por dia e por usuário
        if (resumoIaService.ativo() && financialAnalysisRepository
                .existsByUserIdAndCreatedAtGreaterThanEqual(userId, hoje.atStartOfDay())) {
            return listar(userId);
        }
        // Fora de transação: a chamada à IA não pode segurar uma conexão do banco
        List<FinancialAnalysis> novas = analisar(userId, YearMonth.from(hoje));
        transactionTemplate.executeWithoutResult(s -> {
            financialAnalysisRepository.deleteByUserIdAndCreatedAtGreaterThanEqual(
                    userId, hoje.withDayOfMonth(1).atStartOfDay());
            financialAnalysisRepository.saveAll(novas);
        });
        return listar(userId);
    }

    private List<FinancialAnalysis> analisar(Long userId, YearMonth mes) {
        DashboardResponseDTO painel = dashboardService.buscar(userId, mes);
        ProjectionResponseDTO projecao = projectionService.projetar(userId);
        long atrasadas = billOccurrenceService.listarPendentes(userId).stream().filter(o -> o.atrasada()).count();
        SeverityEnum classificacao = classificar(projecao.previsaoFechamento(), painel.renda());
        if (atrasadas > 0 && classificacao == SeverityEnum.VERDE) {
            classificacao = SeverityEnum.AMARELO;
        }
        String previsao = "A previsão é fechar o mês com " + reais(projecao.previsaoFechamento())
                + " em gastos, para uma renda de " + reais(painel.renda()) + ".";

        List<FinancialAnalysis> analises = new ArrayList<>();
        if (classificacao != SeverityEnum.VERDE) {
            analises.add(nova(userId, null, TypeFinancialEnum.ALERTA_FINANCEIRO, classificacao,
                    previsao + (atrasadas > 0 ? " Contas atrasadas: " + atrasadas + "." : "")));
        }
        analises.addAll(aumentosPorCategoria(userId, mes, painel.gastosPorCategoria()));
        if (projecao.mediaMensal() != null) {
            BigDecimal variacao = variacao(projecao.previsaoFechamento(), projecao.mediaMensal());
            analises.add(nova(userId, null, TypeFinancialEnum.COMPARACAO_HISTORICA, severidadeDoAumento(variacao),
                    "A previsão do mês está " + descrever(variacao) + " da sua média de " + reais(projecao.mediaMensal()) + "."));
        }
        if (!painel.gastosPorCategoria().isEmpty()) {
            CategoryTotalDTO maior = painel.gastosPorCategoria().get(0);
            BigDecimal parte = maior.total().multiply(BigDecimal.valueOf(100))
                    .divide(painel.totalGasto(), 0, RoundingMode.HALF_UP);
            analises.add(nova(userId, maior.categoryId(), TypeFinancialEnum.PADRAO_GASTOS, null,
                    maior.nome() + " é a sua maior categoria do mês: " + reais(maior.total()) + ", " + parte + "% dos gastos."));
        }

        String fatos = "Gasto até agora: " + reais(painel.totalGasto()) + ". Contas pendentes do mês: "
                + reais(painel.totalPendente()) + ". " + previsao;
        String dados = fatos + "\nClassificação: " + classificacao + "\n"
                + analises.stream().map(FinancialAnalysis::getInsight).collect(Collectors.joining("\n"));
        analises.add(nova(userId, null, TypeFinancialEnum.RESUMO_PERIODICO, classificacao,
                resumoIaService.resumir(dados).orElse(fatos)));
        return analises;
    }

    private List<FinancialAnalysis> aumentosPorCategoria(Long userId, YearMonth mes, List<CategoryTotalDTO> atuais) {
        int meses = ProjectionService.MESES_DE_HISTORICO;
        Map<Long, BigDecimal> anteriores = expenseRepository
                .somarPorCategoria(userId, mes.minusMonths(meses).atDay(1), mes.atDay(1).minusDays(1)).stream()
                .collect(Collectors.toMap(CategoryTotalDTO::categoryId, CategoryTotalDTO::total));
        List<FinancialAnalysis> analises = new ArrayList<>();
        for (CategoryTotalDTO atual : atuais) {
            BigDecimal anterior = anteriores.get(atual.categoryId());
            if (anterior == null) {
                continue;
            }
            BigDecimal media = anterior.divide(BigDecimal.valueOf(meses), 2, RoundingMode.HALF_UP);
            if (media.signum() == 0) {
                continue;
            }
            BigDecimal variacao = variacao(atual.total(), media);
            SeverityEnum severidade = severidadeDoAumento(variacao);
            if (severidade != SeverityEnum.VERDE) {
                analises.add(nova(userId, atual.categoryId(), TypeFinancialEnum.CATEGORIA_AUMENTO, severidade,
                        atual.nome() + " já soma " + reais(atual.total()) + " no mês, " + descrever(variacao)
                                + " da média de " + reais(media) + " dos últimos " + meses + " meses."));
            }
        }
        return analises;
    }

    /** Verde até 80% da renda comprometida na previsão, amarelo até 100%, vermelho acima. */
    static SeverityEnum classificar(BigDecimal previsao, BigDecimal renda) {
        if (previsao.compareTo(renda) > 0) {
            return SeverityEnum.VERMELHO;
        }
        return previsao.compareTo(renda.multiply(new BigDecimal("0.80"))) > 0 ? SeverityEnum.AMARELO : SeverityEnum.VERDE;
    }

    /** Amarelo a partir de 20% acima da média, vermelho a partir de 50%. */
    static SeverityEnum severidadeDoAumento(BigDecimal variacao) {
        if (variacao.compareTo(BigDecimal.valueOf(50)) >= 0) {
            return SeverityEnum.VERMELHO;
        }
        return variacao.compareTo(BigDecimal.valueOf(20)) >= 0 ? SeverityEnum.AMARELO : SeverityEnum.VERDE;
    }

    private static BigDecimal variacao(BigDecimal valor, BigDecimal base) {
        return valor.subtract(base).multiply(BigDecimal.valueOf(100)).divide(base, 0, RoundingMode.HALF_UP);
    }

    private static String descrever(BigDecimal variacao) {
        return variacao.abs() + "% " + (variacao.signum() < 0 ? "abaixo" : "acima");
    }

    private static String reais(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(PT_BR).format(valor);
    }

    private FinancialAnalysis nova(Long userId, Long categoryId, TypeFinancialEnum type, SeverityEnum severity, String insight) {
        FinancialAnalysis analise = new FinancialAnalysis();
        analise.setUser(userRepository.getReferenceById(userId));
        analise.setCategory(categoryId == null ? null : categoryRepository.getReferenceById(categoryId));
        analise.setType(type);
        analise.setSeverity(severity);
        analise.setInsight(insight);
        return analise;
    }
}
