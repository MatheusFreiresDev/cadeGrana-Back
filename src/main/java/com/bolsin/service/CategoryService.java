package com.bolsin.service;

import com.bolsin.Dto.CategoryRequestDTO;
import com.bolsin.Dto.CategoryResponseDTO;
import com.bolsin.entidades.Category;
import com.bolsin.exception.RecursoNaoEncontradoException;
import com.bolsin.repository.CategoryRepository;
import com.bolsin.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Nome repetido e exclusão de categoria em uso são barrados pelo banco e viram 409 no handler global. */
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> listar(Long userId) {
        return categoryRepository.findByUserIdOrderByNome(userId).stream().map(CategoryResponseDTO::from).toList();
    }

    @Transactional(readOnly = true)
    public Category buscarDoUsuario(Long id, Long userId) {
        return categoryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada."));
    }

    @Transactional
    public CategoryResponseDTO criar(Long userId, CategoryRequestDTO dto) {
        Category category = new Category();
        category.setUser(userRepository.getReferenceById(userId));
        category.setNome(dto.nome());
        category.setCor(dto.cor());
        return CategoryResponseDTO.from(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponseDTO atualizar(Long id, Long userId, CategoryRequestDTO dto) {
        Category category = buscarDoUsuario(id, userId);
        category.setNome(dto.nome());
        category.setCor(dto.cor());
        return CategoryResponseDTO.from(category);
    }

    @Transactional
    public void excluir(Long id, Long userId) {
        categoryRepository.delete(buscarDoUsuario(id, userId));
    }
}
