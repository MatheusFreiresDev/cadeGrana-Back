package com.bolsin.Dto;

import com.bolsin.entidades.enums.SeverityEnum;
import com.bolsin.entidades.enums.TypeFinancialEnum;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record FinancialAnalysisResponse(Long id, TypeFinancialEnum type, SeverityEnum severity, String insight, CategoryResponseDTO category, LocalDateTime createdAt) {
}
