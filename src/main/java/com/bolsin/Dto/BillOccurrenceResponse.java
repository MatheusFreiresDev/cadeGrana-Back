package com.bolsin.Dto;

import com.bolsin.entidades.enums.StatusBillOcurrence;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record BillOccurrenceResponse(Long id, BigDecimal amount, LocalDate dueDate, StatusBillOcurrence status, LocalDateTime paidAt) {
}
