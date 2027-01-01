package com.bolsin.repository;

import com.bolsin.entidades.Bill;
import com.bolsin.entidades.enums.StatusBillEnum;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface BillRepository extends JpaRepository<Bill,Long> {
    @EntityGraph(attributePaths = "category")
    Optional<Bill> findByIdAndUserId(Long id, Long userId);

    @EntityGraph(attributePaths = "category")
    List<Bill> findByUserIdOrderByDiaVencimento(Long userId);

    @Query("select b.id from Bill b where b.status = :status")
    List<Long> findIdsByStatus(StatusBillEnum status);
}
