package com.bolsin.Dto;

import com.bolsin.entidades.enums.MetodoPagamentoEnum;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseRequest (@Positive BigDecimal amount,
                              @NotBlank String description,
                              @NotNull Long categoryId,
                              @NotNull MetodoPagamentoEnum paymentMethod,
                              String observation,
                              LocalDate date
                              ){
}
