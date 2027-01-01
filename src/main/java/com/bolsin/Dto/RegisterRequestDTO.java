package com.bolsin.Dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record RegisterRequestDTO(
        @NotBlank
        @Size(max = 150)
        String nome,

        @NotBlank
        @Email(message = "Email inválido")
        @Size(max = 255)
        String email,

        @NotBlank
        @Size(min = 8, message = "A senha deve ter no mínimo 8 caracteres")
        String senha,

        @NotNull
        @DecimalMin(value = "0.00")
        @Digits(integer = 13, fraction = 2)
        BigDecimal renda
) {
}
