package com.bolsin.repository;

import com.bolsin.entidades.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findByIdAndUserId(Long id, Long userId);

    List<Category> findByUserIdOrderByNome(Long userId);
}
