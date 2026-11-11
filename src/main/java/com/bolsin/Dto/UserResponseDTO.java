package com.bolsin.Dto;
import java.math.BigDecimal;

public record UserResponseDTO(Long id, String nome, String email, BigDecimal renda ) {
}
