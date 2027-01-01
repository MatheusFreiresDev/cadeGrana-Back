package com.bolsin.Dto;

import com.bolsin.entidades.Expense;
import com.bolsin.entidades.enums.MetodoPagamentoEnum;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseResponseDTO(Long id, BigDecimal amount, String description, LocalDate date, MetodoPagamentoEnum paymentMethod, String observation, CategoryResponseDTO category, BillOccurrenceResponseDTO billOccurrence) {

    public static ExpenseResponseDTO from(Expense e, LocalDate hoje) {
        return new ExpenseResponseDTO(e.getId(), e.getAmount(), e.getDescription(), e.getDate(),
                e.getPaymentMethod(), e.getObservation(), CategoryResponseDTO.from(e.getCategory()),
                e.getBillOccurrence() == null ? null : BillOccurrenceResponseDTO.from(e.getBillOccurrence(), hoje));
    }
}
