package com.bolsin.service;

import com.bolsin.Dto.ExpenseRequestDTO;
import com.bolsin.Dto.ExpenseResponseDTO;
import com.bolsin.entidades.BillOccurrence;
import com.bolsin.entidades.Expense;
import com.bolsin.entidades.enums.StatusBillOccurrenceEnum;
import com.bolsin.exception.RecursoNaoEncontradoException;
import com.bolsin.exception.RegraDeNegocioException;
import com.bolsin.repository.ExpenseRepository;
import com.bolsin.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    private final CategoryService categoryService;
    private final Clock clock;

    /** Despesa vinda do pagamento de uma conta. O flush faz a restrição única falhar aqui, e não só no commit. */
    @Transactional
    public void create(Expense expense) {
        expenseRepository.saveAndFlush(expense);
    }

    @Transactional
    public ExpenseResponseDTO criar(Long userId, ExpenseRequestDTO dto) {
        Expense expense = new Expense();
        expense.setUser(userRepository.getReferenceById(userId));
        expense.setDate(LocalDate.now(clock));
        preencher(expense, userId, dto);
        return ExpenseResponseDTO.from(expenseRepository.save(expense), LocalDate.now(clock));
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponseDTO> listar(Long userId, LocalDate inicio, LocalDate fim) {
        if (inicio.isAfter(fim)) {
            throw new RegraDeNegocioException("A data de início não pode ser depois da data de fim.");
        }
        LocalDate hoje = LocalDate.now(clock);
        return expenseRepository.findByUserIdAndDateBetweenOrderByDateDescIdDesc(userId, inicio, fim).stream()
                .map(e -> ExpenseResponseDTO.from(e, hoje)).toList();
    }

    @Transactional
    public ExpenseResponseDTO atualizar(Long id, Long userId, ExpenseRequestDTO dto) {
        Expense expense = buscarDoUsuario(id, userId);
        preencher(expense, userId, dto);
        return ExpenseResponseDTO.from(expense, LocalDate.now(clock));
    }

    /** Excluir a despesa de uma conta desfaz o pagamento. */
    @Transactional
    public void excluir(Long id, Long userId) {
        Expense expense = buscarDoUsuario(id, userId);
        BillOccurrence occurrence = expense.getBillOccurrence();
        if (occurrence != null) {
            occurrence.setStatus(StatusBillOccurrenceEnum.PENDENTE);
            occurrence.setPaidAt(null);
        }
        expenseRepository.delete(expense);
    }

    private void preencher(Expense expense, Long userId, ExpenseRequestDTO dto) {
        expense.setCategory(categoryService.buscarDoUsuario(dto.categoryId(), userId));
        expense.setAmount(dto.amount());
        expense.setDescription(dto.description());
        expense.setPaymentMethod(dto.paymentMethod());
        expense.setObservation(dto.observation());
        if (dto.date() != null) {
            expense.setDate(dto.date());
        }
    }

    private Expense buscarDoUsuario(Long id, Long userId) {
        return expenseRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Despesa não encontrada."));
    }
}
