package com.bolsin.Dto;

import com.bolsin.entidades.enums.MetodoPagamentoEnum;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseResponse(Long id, BigDecimal amount, String description, LocalDate date, MetodoPagamentoEnum paymentMethod,String observation, CategoryResponseDTO category, BillOccurrenceResponse billOccurrence) {
}
