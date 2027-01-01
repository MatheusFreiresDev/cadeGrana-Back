package com.bolsin.controller;

import com.bolsin.Dto.CategoryRequestDTO;
import com.bolsin.Dto.CategoryResponseDTO;
import com.bolsin.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Categorias")
@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @Operation(summary = "Lista as categorias")
    @GetMapping
    public List<CategoryResponseDTO> listar(@AuthenticationPrincipal Long userId) {
        return categoryService.listar(userId);
    }

    @Operation(summary = "Cria uma categoria")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponseDTO criar(@AuthenticationPrincipal Long userId, @RequestBody @Valid CategoryRequestDTO dto) {
        return categoryService.criar(userId, dto);
    }

    @Operation(summary = "Edita uma categoria")
    @PutMapping("/{id}")
    public CategoryResponseDTO atualizar(@PathVariable Long id, @AuthenticationPrincipal Long userId, @RequestBody @Valid CategoryRequestDTO dto) {
        return categoryService.atualizar(id, userId, dto);
    }

    @Operation(summary = "Exclui uma categoria sem uso")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id, @AuthenticationPrincipal Long userId) {
        categoryService.excluir(id, userId);
    }
}
