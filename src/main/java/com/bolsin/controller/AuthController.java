package com.bolsin.controller;

import com.bolsin.Dto.LoginRequestDTO;
import com.bolsin.Dto.RegisterRequestDTO;
import com.bolsin.Dto.TokenResponseDTO;
import com.bolsin.Dto.UserResponseDTO;
import com.bolsin.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Autenticação")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @Operation(summary = "Cadastra um usuário")
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponseDTO registrar(@RequestBody @Valid RegisterRequestDTO dto) {
        return userService.cadastrar(dto);
    }

    @Operation(summary = "Faz login e devolve o token JWT")
    @PostMapping("/login")
    public TokenResponseDTO login(@RequestBody @Valid LoginRequestDTO dto) {
        return userService.login(dto);
    }
}
