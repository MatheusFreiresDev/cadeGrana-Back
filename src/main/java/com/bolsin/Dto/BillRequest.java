package com.bolsin.Dto;

import com.bolsin.entidades.enums.PeriodicidadeEnum;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record BillRequest(@NotBlank String nome,
                          @Positive BigDecimal valor,
                          Long categoryId,
                          @Min(1) @Max(31) Integer diaVencimento, PeriodicidadeEnum periodicidade){
}
