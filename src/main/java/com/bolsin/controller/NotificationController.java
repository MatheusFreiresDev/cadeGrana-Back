package com.bolsin.controller;

import com.bolsin.Dto.NotificationResponseDTO;
import com.bolsin.Dto.UpdateAntecedenciaRequestDTO;
import com.bolsin.Dto.UserResponseDTO;
import com.bolsin.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Notificações")
@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @Operation(summary = "Lembretes de contas atrasadas ou perto do vencimento")
    @GetMapping
    public List<NotificationResponseDTO> listar(@AuthenticationPrincipal Long userId) {
        return notificationService.listar(userId);
    }

    @Operation(summary = "Define com quantos dias de antecedência avisar, de 0 a 28")
    @PatchMapping("/antecedencia")
    public UserResponseDTO atualizarAntecedencia(@AuthenticationPrincipal Long userId, @RequestBody @Valid UpdateAntecedenciaRequestDTO dto) {
        return notificationService.atualizarAntecedencia(userId, dto.dias());
    }
}
