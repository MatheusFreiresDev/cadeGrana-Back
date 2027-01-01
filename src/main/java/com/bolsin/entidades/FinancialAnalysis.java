package com.bolsin.entidades;

import com.bolsin.entidades.enums.SeverityEnum;
import com.bolsin.entidades.enums.TypeFinancialEnum;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter

public class FinancialAnalysis {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JoinColumn(name = "user_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    @JoinColumn(name = "category_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private Category category;

    @Enumerated(value = EnumType.STRING)
    private TypeFinancialEnum type;
    @Enumerated(value = EnumType.STRING)
    private SeverityEnum severity;
    private String insight;
    @CreationTimestamp
    private LocalDateTime createdAt;
}
