package com.bolsin.service;

import com.bolsin.Dto.DashboardResponseDTO;
import com.bolsin.Dto.ProjectionResponseDTO;
import com.bolsin.entidades.enums.TendenciaEnum;
import com.bolsin.repository.ExpenseRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProjectionServiceTest {

    // Hoje é 11/04: faltam 19 dias. Gasto 500, pendente 200, renda 1000
    private final YearMonth abril = YearMonth.of(2027, 4);
    private final DashboardService dashboard = mock();
    private final ExpenseRepository expenses = mock();
    private final ProjectionService service = new ProjectionService(dashboard, expenses,
            Clock.fixed(Instant.parse("2027-04-11T15:00:00Z"), ZoneId.of("America/Sao_Paulo")));

    ProjectionServiceTest() {
        when(dashboard.buscar(1L, abril)).thenReturn(new DashboardResponseDTO(abril, n("1000"), n("500"), n("200"),
                n("500"), n("70"), List.of(), n("0"), null));
        when(expenses.somar(eq(1L), any(), any())).thenReturn(BigDecimal.ZERO);
    }

    @Test
    void usaORitmoDoHistorico() {
        gastoDoMes(1, "300");
        gastoDoMes(2, "300");
        gastoDoMes(3, "600");
        // 900 em 90 dias = 10 por dia
        when(expenses.somarSemContas(1L, LocalDate.of(2027, 1, 1), LocalDate.of(2027, 3, 31))).thenReturn(n("900"));

        ProjectionResponseDTO p = service.projetar(1L);

        assertThat(p.mediaMensal()).isEqualByComparingTo("400");
        assertThat(p.tendencia()).isEqualTo(TendenciaEnum.SUBINDO);
        assertThat(p.previsaoFechamento()).isEqualByComparingTo("890");
        assertThat(p.saldoPrevisto()).isEqualByComparingTo("110");
    }

    @Test
    void mesesAntesDoPrimeiroGastoNaoContamNaMedia() {
        gastoDoMes(3, "310");
        when(expenses.somarSemContas(1L, LocalDate.of(2027, 3, 1), LocalDate.of(2027, 3, 31))).thenReturn(n("310"));

        ProjectionResponseDTO p = service.projetar(1L);

        assertThat(p.mediaMensal()).isEqualByComparingTo("310");
        assertThat(p.tendencia()).isNull();
        assertThat(p.previsaoFechamento()).isEqualByComparingTo("890");
    }

    @Test
    void semHistoricoUsaORitmoDoMesAtual() {
        when(expenses.somarSemContas(1L, LocalDate.of(2027, 4, 1), LocalDate.of(2027, 4, 11))).thenReturn(n("110"));

        ProjectionResponseDTO p = service.projetar(1L);

        assertThat(p.mediaMensal()).isNull();
        assertThat(p.previsaoFechamento()).isEqualByComparingTo("890");
    }

    private void gastoDoMes(int mes, String total) {
        YearMonth m = YearMonth.of(2027, mes);
        when(expenses.somar(1L, m.atDay(1), m.atEndOfMonth())).thenReturn(n(total));
    }

    private static BigDecimal n(String valor) {
        return new BigDecimal(valor);
    }
}
