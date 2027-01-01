package com.bolsin.Dto;

import com.bolsin.entidades.enums.PeriodicidadeEnum;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

// nome até 200: é copiado para bill_occurrence.nome, que é VARCHAR(200)
public record BillRequestDTO(@NotBlank @Size(max = 200) String nome,
                             @NotNull @Positive @Digits(integer = 13, fraction = 2) BigDecimal valor,
                             @NotNull Long categoryId,
                             @NotNull @Min(1) @Max(31) Integer diaVencimento,
                             @NotNull PeriodicidadeEnum periodicidade) {
}
