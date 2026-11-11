package com.bolsin.entidades;

import com.bolsin.entidades.enums.StatusBillOcurrence;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class BillOccurrence {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @JoinColumn(name = "bill_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private Bill bill;
    private String nome;
    @Column(precision = 15, scale = 2)
    private BigDecimal amount;
    private LocalDate dueDate;
    @Enumerated(EnumType.STRING)
    private StatusBillOcurrence status;
    private LocalDateTime paidAt;
    private LocalDateTime createdAt;
    @OneToOne(mappedBy = "billOccurrence", fetch = FetchType.LAZY)
    private Expense expense;

}
