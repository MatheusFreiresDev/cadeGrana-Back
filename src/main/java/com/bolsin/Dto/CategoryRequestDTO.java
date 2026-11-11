package com.bolsin.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CategoryRequestDTO(
        @NotBlank
        String nome,

        @Pattern(
                regexp = "^#[0-9A-Fa-f]{6}$",
                message = "A cor deve estar no formato hexadecimal, ex: #FF5733"
        )
        String cor
) {}