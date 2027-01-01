package com.bolsin.Dto;

import com.bolsin.entidades.BillOccurrence;
import com.bolsin.entidades.enums.StatusBillOccurrenceEnum;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record BillOccurrenceResponseDTO(Long id, String nome, BigDecimal amount, LocalDate dueDate, StatusBillOccurrenceEnum status, boolean atrasada, LocalDateTime paidAt) {

    public static BillOccurrenceResponseDTO from(BillOccurrence o, LocalDate hoje) {
        boolean atrasada = o.getStatus() == StatusBillOccurrenceEnum.PENDENTE && o.getDueDate().isBefore(hoje);
        return new BillOccurrenceResponseDTO(o.getId(), o.getNome(), o.getAmount(), o.getDueDate(),
                o.getStatus(), atrasada, o.getPaidAt());
    }
}
