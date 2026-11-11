package com.bolsin.Dto;

import com.bolsin.entidades.enums.PeriodicidadeEnum;
import com.bolsin.entidades.enums.StatusBillEnum;

import java.math.BigDecimal;

public record BillResponse(Long id, String nome, BigDecimal valor, Integer diaVencimento, PeriodicidadeEnum periodicidade, StatusBillEnum status, CategoryResponseDTO category) {
}
