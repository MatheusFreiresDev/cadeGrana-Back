package com.bolsin.Dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

public record DashboardResponseDTO(
        @Schema(type = "string", example = "2027-01")
        YearMonth mes,
        BigDecimal renda,
        BigDecimal totalGasto,
        @Schema(description = "Contas do mês ainda não pagas")
        BigDecimal totalPendente,
        @Schema(description = "renda - totalGasto")
        BigDecimal saldo,
        @Schema(description = "(totalGasto + totalPendente) / renda, em %. Nulo se a renda for zero")
        BigDecimal percentualComprometido,
        List<CategoryTotalDTO> gastosPorCategoria,
        BigDecimal totalGastoMesAnterior,
        @Schema(description = "Variação do totalGasto sobre o mês anterior, em %. Nulo se não houve gasto no mês anterior")
        BigDecimal variacaoPercentual
) {
}
