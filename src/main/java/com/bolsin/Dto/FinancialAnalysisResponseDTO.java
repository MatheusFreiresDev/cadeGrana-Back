package com.bolsin.Dto;

import com.bolsin.entidades.FinancialAnalysis;
import com.bolsin.entidades.enums.SeverityEnum;
import com.bolsin.entidades.enums.TypeFinancialEnum;

import java.time.LocalDateTime;

public record FinancialAnalysisResponseDTO(Long id, TypeFinancialEnum type, SeverityEnum severity, String insight, CategoryResponseDTO category, LocalDateTime createdAt) {

    public static FinancialAnalysisResponseDTO from(FinancialAnalysis a) {
        return new FinancialAnalysisResponseDTO(a.getId(), a.getType(), a.getSeverity(), a.getInsight(),
                a.getCategory() == null ? null : CategoryResponseDTO.from(a.getCategory()), a.getCreatedAt());
    }
}
