package com.bolsin.controller;

import com.bolsin.Dto.ProjectionResponseDTO;
import com.bolsin.service.ProjectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Projeções")
@RestController
@RequestMapping("/projections")
@RequiredArgsConstructor
public class ProjectionController {

    private final ProjectionService projectionService;

    @Operation(summary = "Média, tendência e previsão de fechamento do mês atual")
    @GetMapping
    public ProjectionResponseDTO projetar(@AuthenticationPrincipal Long userId) {
        return projectionService.projetar(userId);
    }
}
