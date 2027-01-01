package com.bolsin.controller;

import com.bolsin.Dto.FinancialAnalysisResponseDTO;
import com.bolsin.service.FinancialAnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Análises")
@RestController
@RequestMapping("/analyses")
@RequiredArgsConstructor
public class FinancialAnalysisController {

    private final FinancialAnalysisService financialAnalysisService;

    @Operation(summary = "Lista as análises, das mais recentes às mais antigas")
    @GetMapping
    public List<FinancialAnalysisResponseDTO> listar(@AuthenticationPrincipal Long userId) {
        return financialAnalysisService.listar(userId);
    }

    @Operation(summary = "Gera de novo as análises do mês atual; com IA ligada, no máximo uma vez por dia")
    @PostMapping("/gerar")
    public List<FinancialAnalysisResponseDTO> gerar(@AuthenticationPrincipal Long userId) {
        return financialAnalysisService.gerar(userId);
    }
}
