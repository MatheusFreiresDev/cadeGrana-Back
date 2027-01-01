package com.bolsin.service;

import com.bolsin.Dto.CategoryTotalDTO;
import com.bolsin.Dto.DashboardResponseDTO;
import com.bolsin.entidades.enums.StatusBillOccurrenceEnum;
import com.bolsin.repository.BillOccurrenceRepository;
import com.bolsin.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final UserService userService;
    private final ExpenseRepository expenseRepository;
    private final BillOccurrenceRepository billOccurrenceRepository;
    private final Clock clock;

    @Transactional(readOnly = true)
    public DashboardResponseDTO buscar(Long userId, YearMonth mesPedido) {
        YearMonth mes = mesPedido != null ? mesPedido : YearMonth.now(clock);
        // shortcut: usa a renda atual em qualquer mês, guardar histórico de renda se os meses passados precisarem ser exatos
        BigDecimal renda = userService.buscar(userId).renda();
        List<CategoryTotalDTO> porCategoria = gastosPorCategoria(userId, mes);
        BigDecimal gasto = somar(porCategoria);
        BigDecimal gastoAnterior = somar(gastosPorCategoria(userId, mes.minusMonths(1)));
        BigDecimal pendente = billOccurrenceRepository.somarPorPeriodo(
                userId, StatusBillOccurrenceEnum.PENDENTE, mes.atDay(1), mes.atEndOfMonth());

        return new DashboardResponseDTO(mes, renda, gasto, pendente, renda.subtract(gasto),
                percentual(gasto.add(pendente), renda), porCategoria,
                gastoAnterior, percentual(gasto.subtract(gastoAnterior), gastoAnterior));
    }

    private List<CategoryTotalDTO> gastosPorCategoria(Long userId, YearMonth mes) {
        return expenseRepository.somarPorCategoria(userId, mes.atDay(1), mes.atEndOfMonth());
    }

    private static BigDecimal somar(List<CategoryTotalDTO> totais) {
        return totais.stream().map(CategoryTotalDTO::total).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static BigDecimal percentual(BigDecimal parte, BigDecimal todo) {
        return todo.signum() == 0 ? null
                : parte.multiply(BigDecimal.valueOf(100)).divide(todo, 2, RoundingMode.HALF_UP);
    }
}
