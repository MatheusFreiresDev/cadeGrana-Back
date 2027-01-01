package com.bolsin.controller;

import com.bolsin.Dto.BillRequestDTO;
import com.bolsin.Dto.BillResponseDTO;
import com.bolsin.entidades.enums.StatusBillEnum;
import com.bolsin.service.BillService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Contas")
@RestController
@RequestMapping("/bills")
@RequiredArgsConstructor
public class BillController {

    private final BillService billService;

    @Operation(summary = "Lista as contas")
    @GetMapping
    public List<BillResponseDTO> listar(@AuthenticationPrincipal Long userId) {
        return billService.listar(userId);
    }

    @Operation(summary = "Busca uma conta")
    @GetMapping("/{id}")
    public BillResponseDTO buscar(@PathVariable Long id, @AuthenticationPrincipal Long userId) {
        return billService.buscar(id, userId);
    }

    @Operation(summary = "Cria uma conta e a ocorrência deste mês")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BillResponseDTO criar(@AuthenticationPrincipal Long userId, @RequestBody @Valid BillRequestDTO dto) {
        return billService.criar(userId, dto);
    }

    @Operation(summary = "Edita uma conta; vale para as próximas ocorrências")
    @PutMapping("/{id}")
    public BillResponseDTO atualizar(@PathVariable Long id, @AuthenticationPrincipal Long userId, @RequestBody @Valid BillRequestDTO dto) {
        return billService.atualizar(id, userId, dto);
    }

    @Operation(summary = "Ativa uma conta")
    @PatchMapping("/{id}/ativar")
    public BillResponseDTO ativar(@PathVariable Long id, @AuthenticationPrincipal Long userId) {
        return billService.alterarStatus(id, userId, StatusBillEnum.ATIVA);
    }

    @Operation(summary = "Inativa uma conta")
    @PatchMapping("/{id}/inativar")
    public BillResponseDTO inativar(@PathVariable Long id, @AuthenticationPrincipal Long userId) {
        return billService.alterarStatus(id, userId, StatusBillEnum.INATIVA);
    }

    @Operation(summary = "Exclui uma conta sem pagamentos")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id, @AuthenticationPrincipal Long userId) {
        billService.excluir(id, userId);
    }
}
