package com.bolsin.repository;

import com.bolsin.Dto.CategoryTotalDTO;
import com.bolsin.entidades.Expense;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ExpenseRepository extends JpaRepository<Expense,Long> {
    Optional<Expense> findByIdAndUserId(Long id, Long userId);

    @EntityGraph(attributePaths = {"category", "billOccurrence"})
    List<Expense> findByUserIdAndDateBetweenOrderByDateDescIdDesc(Long userId, LocalDate inicio, LocalDate fim);

    @Query("""
            select new com.bolsin.Dto.CategoryTotalDTO(c.id, c.nome, c.cor, sum(e.amount))
            from Expense e join e.category c
            where e.user.id = :userId and e.date between :inicio and :fim
            group by c.id, c.nome, c.cor
            order by sum(e.amount) desc, c.nome
            """)
    List<CategoryTotalDTO> somarPorCategoria(Long userId, LocalDate inicio, LocalDate fim);

    @Query("""
            select coalesce(sum(e.amount), 0) from Expense e
            where e.user.id = :userId and e.date between :inicio and :fim
            """)
    BigDecimal somar(Long userId, LocalDate inicio, LocalDate fim);

    @Query("""
            select coalesce(sum(e.amount), 0) from Expense e
            where e.user.id = :userId and e.billOccurrence is null and e.date between :inicio and :fim
            """)
    BigDecimal somarSemContas(Long userId, LocalDate inicio, LocalDate fim);
}
