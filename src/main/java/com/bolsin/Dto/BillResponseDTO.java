package com.bolsin.Dto;

import com.bolsin.entidades.Bill;
import com.bolsin.entidades.enums.PeriodicidadeEnum;
import com.bolsin.entidades.enums.StatusBillEnum;

import java.math.BigDecimal;

public record BillResponseDTO(Long id, String nome, BigDecimal valor, Integer diaVencimento, PeriodicidadeEnum periodicidade, StatusBillEnum status, CategoryResponseDTO category) {

    public static BillResponseDTO from(Bill b) {
        return new BillResponseDTO(b.getId(), b.getNome(), b.getValor(), b.getDiaVencimento(),
                b.getPeriodicidade(), b.getStatus(), CategoryResponseDTO.from(b.getCategory()));
    }
}
