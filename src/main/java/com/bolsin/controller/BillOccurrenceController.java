package com.bolsin.controller;

import com.bolsin.Dto.BillOccurrenceResponseDTO;
import com.bolsin.Dto.PayBillOccurrenceRequestDTO;
import com.bolsin.service.BillOccurrenceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Ocorrências de contas")
@RestController
@RequestMapping("/bill-occurrences")
@RequiredArgsConstructor
public class BillOccurrenceController {

    private final BillOccurrenceService billOccurrenceService;

    @Operation(summary = "Lista as contas a pagar, por vencimento, incluindo as atrasadas")
    @GetMapping("/pendentes")
    public List<BillOccurrenceResponseDTO> listarPendentes(@AuthenticationPrincipal Long userId) {
        return billOccurrenceService.listarPendentes(userId);
    }

    @Operation(summary = "Paga uma ocorrência e cria a despesa")
    @PostMapping("/{id}/pagar")
    public BillOccurrenceResponseDTO pagar(@PathVariable Long id, @AuthenticationPrincipal Long userId, @RequestBody @Valid PayBillOccurrenceRequestDTO dto) {
        return billOccurrenceService.marcarComoPago(id, userId, dto.paymentMethod());
    }
}
