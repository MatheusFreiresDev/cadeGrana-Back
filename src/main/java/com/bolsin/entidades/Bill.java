package com.bolsin.entidades;

import com.bolsin.entidades.enums.PeriodicidadeEnum;
import com.bolsin.entidades.enums.StatusBillEnum;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Bill {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    @Column(precision = 15,scale = 2)
    private BigDecimal valor;
    @JoinColumn(name = "category_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private Category category;
    @Min(1)
    @Max(31)
    private Integer diaVencimento;
    @Enumerated(value = EnumType.STRING)
    private PeriodicidadeEnum periodicidade;
    @Enumerated(value = EnumType.STRING)
    private StatusBillEnum status;
    @JoinColumn(name = "user_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private User user;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
