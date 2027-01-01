package com.bolsin.controller;

import com.bolsin.Dto.ExpenseRequestDTO;
import com.bolsin.Dto.ExpenseResponseDTO;
import com.bolsin.service.ExpenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Despesas")
@RestController
@RequestMapping("/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @Operation(summary = "Lista as despesas do período, com início e fim inclusos")
    @GetMapping
    public List<ExpenseResponseDTO> listar(@AuthenticationPrincipal Long userId, @RequestParam LocalDate inicio, @RequestParam LocalDate fim) {
        return expenseService.listar(userId, inicio, fim);
    }

    @Operation(summary = "Cria uma despesa; sem data, usa a de hoje")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExpenseResponseDTO criar(@AuthenticationPrincipal Long userId, @RequestBody @Valid ExpenseRequestDTO dto) {
        return expenseService.criar(userId, dto);
    }

    @Operation(summary = "Edita uma despesa")
    @PutMapping("/{id}")
    public ExpenseResponseDTO atualizar(@PathVariable Long id, @AuthenticationPrincipal Long userId, @RequestBody @Valid ExpenseRequestDTO dto) {
        return expenseService.atualizar(id, userId, dto);
    }

    @Operation(summary = "Exclui uma despesa; se veio de uma conta, desfaz o pagamento")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id, @AuthenticationPrincipal Long userId) {
        expenseService.excluir(id, userId);
    }
}
