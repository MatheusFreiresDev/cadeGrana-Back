package com.bolsin.repository;

import com.bolsin.entidades.FinancialAnalysis;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface FinancialAnalysisRepository extends JpaRepository<FinancialAnalysis,Long> {
    @EntityGraph(attributePaths = "category")
    List<FinancialAnalysis> findByUserIdOrderByIdDesc(Long userId);

    boolean existsByUserIdAndCreatedAtGreaterThanEqual(Long userId, LocalDateTime inicio);

    void deleteByUserIdAndCreatedAtGreaterThanEqual(Long userId, LocalDateTime inicio);
}
