package com.bolsin.Dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(
        @Email(message = "Email inválido")
        @NotBlank
        String email,

        @NotBlank
        String senha
) {
}