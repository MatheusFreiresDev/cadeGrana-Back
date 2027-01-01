package com.bolsin.service;

import com.bolsin.Dto.DashboardResponseDTO;
import com.bolsin.Dto.ProjectionResponseDTO;
import com.bolsin.entidades.enums.TendenciaEnum;
import com.bolsin.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectionService {

    static final int MESES_DE_HISTORICO = 3;
    private static final BigDecimal MARGEM_ESTAVEL = new BigDecimal("0.10");

    private final DashboardService dashboardService;
    private final ExpenseRepository expenseRepository;
    private final Clock clock;

    @Transactional(readOnly = true)
    public ProjectionResponseDTO projetar(Long userId) {
        LocalDate hoje = LocalDate.now(clock);
        YearMonth mes = YearMonth.from(hoje);
        DashboardResponseDTO atual = dashboardService.buscar(userId, mes);
        List<BigDecimal> historico = historico(userId, mes);

        BigDecimal previsao = atual.totalGasto().add(atual.totalPendente())
                .add(gastoVariavelRestante(userId, hoje, mes, historico.size()));
        return new ProjectionResponseDTO(mes, historico.isEmpty() ? null : media(historico), tendencia(historico),
                previsao, atual.renda().subtract(previsao));
    }

    /** Totais dos meses completos, do mais antigo ao mais recente, a partir do primeiro mês com gasto. */
    private List<BigDecimal> historico(Long userId, YearMonth mes) {
        List<BigDecimal> totais = new ArrayList<>();
        for (int i = MESES_DE_HISTORICO; i >= 1; i--) {
            YearMonth anterior = mes.minusMonths(i);
            BigDecimal total = expenseRepository.somar(userId, anterior.atDay(1), anterior.atEndOfMonth());
            if (!totais.isEmpty() || total.signum() > 0) {
                totais.add(total);
            }
        }
        return totais;
    }

    /** Contas ficam de fora: já entram pelo valor exato, pagas ou pendentes. Sem histórico não estima: uma compra grande no dia 1 viraria 30. */
    private BigDecimal gastoVariavelRestante(Long userId, LocalDate hoje, YearMonth mes, int mesesDeHistorico) {
        if (mesesDeHistorico == 0) {
            return BigDecimal.ZERO;
        }
        LocalDate inicio = mes.minusMonths(mesesDeHistorico).atDay(1);
        LocalDate fim = mes.atDay(1).minusDays(1);
        long diasObservados = ChronoUnit.DAYS.between(inicio, fim) + 1;
        long diasRestantes = mes.lengthOfMonth() - hoje.getDayOfMonth();
        return expenseRepository.somarSemContas(userId, inicio, fim)
                .multiply(BigDecimal.valueOf(diasRestantes))
                .divide(BigDecimal.valueOf(diasObservados), 2, RoundingMode.HALF_UP);
    }

    private static TendenciaEnum tendencia(List<BigDecimal> historico) {
        if (historico.size() < 2) {
            return null;
        }
        BigDecimal base = media(historico.subList(0, historico.size() - 1));
        BigDecimal diferenca = historico.get(historico.size() - 1).subtract(base);
        if (diferenca.abs().compareTo(base.multiply(MARGEM_ESTAVEL)) <= 0) {
            return TendenciaEnum.ESTAVEL;
        }
        return diferenca.signum() > 0 ? TendenciaEnum.SUBINDO : TendenciaEnum.CAINDO;
    }

    private static BigDecimal media(List<BigDecimal> valores) {
        return valores.stream().reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(valores.size()), 2, RoundingMode.HALF_UP);
    }
}
