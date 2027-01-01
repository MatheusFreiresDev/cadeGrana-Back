package com.bolsin.Dto;

import com.bolsin.entidades.BillOccurrence;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record NotificationResponseDTO(
        Long billOccurrenceId,
        String nome,
        BigDecimal amount,
        LocalDate dueDate,
        @Schema(description = "0 vence hoje; negativo está atrasada")
        long diasParaVencer
) {
    public static NotificationResponseDTO from(BillOccurrence o, LocalDate hoje) {
        return new NotificationResponseDTO(o.getId(), o.getNome(), o.getAmount(), o.getDueDate(),
                ChronoUnit.DAYS.between(hoje, o.getDueDate()));
    }
}
