package com.bolsin.repository;

import com.bolsin.entidades.BillOccurrence;
import com.bolsin.entidades.enums.StatusBillEnum;
import com.bolsin.entidades.enums.StatusBillOccurrenceEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BillOccurrenceRepository extends JpaRepository<BillOccurrence,Long> {
    Optional<BillOccurrence> findByIdAndBillUserId(Long id, Long userId);

    List<BillOccurrence> findByBillUserIdAndStatusOrderByDueDate(Long userId, StatusBillOccurrenceEnum status);

    List<BillOccurrence> findByBillUserIdAndBillStatusAndStatusAndDueDateLessThanEqualOrderByDueDate(
            Long userId, StatusBillEnum billStatus, StatusBillOccurrenceEnum status, LocalDate limite);

    boolean existsByBillIdAndDueDateBetween(Long billId, LocalDate inicio, LocalDate fim);

    boolean existsByBillIdAndStatus(Long billId, StatusBillOccurrenceEnum status);

    @Query("""
            select coalesce(sum(o.amount), 0) from BillOccurrence o
            where o.bill.user.id = :userId and o.status = :status and o.dueDate between :inicio and :fim
            """)
    BigDecimal somarPorPeriodo(Long userId, StatusBillOccurrenceEnum status, LocalDate inicio, LocalDate fim);

    void deleteByBillId(Long billId);
}
