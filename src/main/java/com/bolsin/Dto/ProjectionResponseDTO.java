package com.bolsin.Dto;

import com.bolsin.entidades.enums.TendenciaEnum;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.YearMonth;

public record ProjectionResponseDTO(
        @Schema(type = "string", example = "2027-01")
        YearMonth mes,
        @Schema(description = "Média de gasto dos últimos meses completos, até 3. Nulo sem histórico")
        BigDecimal mediaMensal,
        @Schema(description = "Último mês completo contra a média dos anteriores. Nulo com menos de 2 meses de histórico")
        TendenciaEnum tendencia,
        @Schema(description = "Gasto atual + contas pendentes + gasto do dia a dia estimado até o fim do mês (só com histórico)")
        BigDecimal previsaoFechamento,
        @Schema(description = "renda - previsaoFechamento")
        BigDecimal saldoPrevisto
) {
}
