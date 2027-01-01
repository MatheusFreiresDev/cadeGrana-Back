package com.bolsin.controller;

import com.bolsin.Dto.DashboardResponseDTO;
import com.bolsin.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;

@Tag(name = "Dashboard")
@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @Operation(summary = "Resumo do mês; sem o parâmetro, usa o mês atual")
    @GetMapping
    public DashboardResponseDTO buscar(
            @AuthenticationPrincipal Long userId,
            @Parameter(schema = @Schema(type = "string", example = "2027-01")) @RequestParam(required = false) YearMonth mes) {
        return dashboardService.buscar(userId, mes);
    }
}
