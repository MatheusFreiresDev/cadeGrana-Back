package com.bolsin.controller;

import com.bolsin.Dto.UpdateRendaRequestDTO;
import com.bolsin.Dto.UserResponseDTO;
import com.bolsin.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Usuário")
@RestController
@RequestMapping("/users/me")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "Dados do usuário logado")
    @GetMapping
    public UserResponseDTO buscar(@AuthenticationPrincipal Long userId) {
        return userService.buscar(userId);
    }

    @Operation(summary = "Atualiza a renda")
    @PatchMapping("/renda")
    public UserResponseDTO atualizarRenda(@AuthenticationPrincipal Long userId, @RequestBody @Valid UpdateRendaRequestDTO dto) {
        return userService.atualizarRenda(userId, dto.renda());
    }
}
