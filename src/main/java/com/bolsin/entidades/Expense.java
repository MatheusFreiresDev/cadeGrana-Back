package com.bolsin.entidades;

import com.bolsin.entidades.enums.MetodoPagamentoEnum;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Expense {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(precision = 15, scale = 2)
    private BigDecimal amount;
    private String description;
    @JoinColumn(name = "category_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private Category category;
    private LocalDate date;
    @Enumerated(EnumType.STRING)
    private MetodoPagamentoEnum paymentMethod;
    private String observation;
    @JoinColumn(name = "bill_occurrence_id")
    @OneToOne(fetch = FetchType.LAZY)
    private BillOccurrence billOccurrence;
    @JoinColumn(name = "user_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private User user;
    @CreationTimestamp
    private LocalDateTime createdAt;
    @UpdateTimestamp
    private LocalDateTime updatedAt;

}
