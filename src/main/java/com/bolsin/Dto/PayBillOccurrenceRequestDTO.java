package com.bolsin.Dto;

import com.bolsin.entidades.enums.MetodoPagamentoEnum;
import jakarta.validation.constraints.NotNull;

public record PayBillOccurrenceRequestDTO(@NotNull MetodoPagamentoEnum paymentMethod) {}
