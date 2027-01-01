package com.bolsin.Dto;

import com.bolsin.entidades.Category;

public record CategoryResponseDTO(
        Long id,
        String nome,
        String cor
) {
    public static CategoryResponseDTO from(Category c) {
        return new CategoryResponseDTO(c.getId(), c.getNome(), c.getCor());
    }
}
