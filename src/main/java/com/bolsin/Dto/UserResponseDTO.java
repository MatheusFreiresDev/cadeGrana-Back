package com.bolsin.Dto;

import com.bolsin.entidades.User;

import java.math.BigDecimal;

public record UserResponseDTO(Long id, String nome, String email, BigDecimal renda, Integer diasAntecedencia) {

    public static UserResponseDTO from(User u) {
        return new UserResponseDTO(u.getId(), u.getNome(), u.getEmail(), u.getRenda(), u.getDiasAntecedencia());
    }
}
