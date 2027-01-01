package com.bolsin.Dto;

import com.bolsin.entidades.enums.MetodoPagamentoEnum;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseRequestDTO(@NotNull @Positive @Digits(integer = 13, fraction = 2) BigDecimal amount,
                                @NotBlank @Size(max = 250) String description,
                                @NotNull Long categoryId,
                                @NotNull MetodoPagamentoEnum paymentMethod,
                                String observation,
                                LocalDate date) {
}
