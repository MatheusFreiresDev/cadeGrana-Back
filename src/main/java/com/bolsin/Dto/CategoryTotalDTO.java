package com.bolsin.Dto;

import java.math.BigDecimal;

public record CategoryTotalDTO(Long categoryId, String nome, String cor, BigDecimal total) {
}
