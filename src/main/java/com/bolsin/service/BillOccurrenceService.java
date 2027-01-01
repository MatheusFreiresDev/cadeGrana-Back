package com.bolsin.service;

import com.bolsin.Dto.BillOccurrenceResponseDTO;
import com.bolsin.entidades.Bill;
import com.bolsin.entidades.BillOccurrence;
import com.bolsin.entidades.Expense;
import com.bolsin.entidades.enums.MetodoPagamentoEnum;
import com.bolsin.entidades.enums.StatusBillEnum;
import com.bolsin.entidades.enums.StatusBillOccurrenceEnum;
import com.bolsin.exception.ConflitoException;
import com.bolsin.exception.RecursoNaoEncontradoException;
import com.bolsin.repository.BillOccurrenceRepository;
import com.bolsin.repository.BillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BillOccurrenceService {

    private final BillOccurrenceRepository billOccurrenceRepository;
    private final BillRepository billRepository;
    private final ExpenseService expenseService;
    private final Clock clock;

    @Transactional(readOnly = true)
    public List<BillOccurrenceResponseDTO> listarPendentes(Long userId) {
        LocalDate hoje = LocalDate.now(clock);
        return billOccurrenceRepository
                .findByBillUserIdAndStatusOrderByDueDate(userId, StatusBillOccurrenceEnum.PENDENTE).stream()
                .map(o -> BillOccurrenceResponseDTO.from(o, hoje)).toList();
    }

    @Transactional
    public BillOccurrenceResponseDTO marcarComoPago(Long id, Long userId, MetodoPagamentoEnum metodoPagamentoEnum) {
        BillOccurrence occurrence = billOccurrenceRepository.findByIdAndBillUserId(id, userId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ocorrência não encontrada."));

        if (occurrence.getStatus() == StatusBillOccurrenceEnum.PAGA) {
            throw jaPaga();
        }

        Expense expense = new Expense();
        expense.setAmount(occurrence.getAmount());
        expense.setDescription(occurrence.getNome());
        expense.setPaymentMethod(metodoPagamentoEnum);
        expense.setCategory(occurrence.getBill().getCategory());
        expense.setDate(LocalDate.now(clock));
        expense.setUser(occurrence.getBill().getUser());
        expense.setBillOccurrence(occurrence);

        try {
            expenseService.create(expense);
        } catch (DataIntegrityViolationException e) {
            // Dois pagamentos ao mesmo tempo: uk_expense_bill_occurrence barra o segundo
            throw jaPaga();
        }

        occurrence.setPaidAt(LocalDateTime.now(clock));
        occurrence.setStatus(StatusBillOccurrenceEnum.PAGA);
        return BillOccurrenceResponseDTO.from(occurrence, LocalDate.now(clock));
    }

    /**
     * Gera a ocorrência deste mês e, quando já está no prazo do aviso, a do mês que vem.
     * Pode ser chamado várias vezes: cada conta tem no máximo uma ocorrência por mês.
     */
    @Transactional
    public void gerarOcorrencias(Long billId) {
        Bill bill = billRepository.findById(billId).orElse(null);
        if (bill == null || bill.getStatus() != StatusBillEnum.ATIVA) {
            return;
        }
        LocalDate hoje = LocalDate.now(clock);
        YearMonth mes = YearMonth.from(hoje);
        gerar(bill, mes);
        LocalDate proximo = Vencimento.noMes(mes.plusMonths(1), bill.getDiaVencimento());
        if (!proximo.isAfter(hoje.plusDays(bill.getUser().getDiasAntecedencia()))) {
            gerar(bill, mes.plusMonths(1));
        }
    }

    private void gerar(Bill bill, YearMonth mes) {
        LocalDate vencimento = Vencimento.noMes(mes, bill.getDiaVencimento());
        // shortcut: createdAt usa o fuso da JVM, fora do Dockerfile rodar com -Duser.timezone=America/Sao_Paulo
        boolean venceuAntesDeExistir = vencimento.isBefore(bill.getCreatedAt().toLocalDate());
        if (venceuAntesDeExistir || billOccurrenceRepository
                .existsByBillIdAndDueDateBetween(bill.getId(), mes.atDay(1), mes.atEndOfMonth())) {
            return;
        }
        BillOccurrence occurrence = new BillOccurrence();
        occurrence.setBill(bill);
        occurrence.setNome(bill.getNome());
        occurrence.setAmount(bill.getValor());
        occurrence.setDueDate(vencimento);
        occurrence.setStatus(StatusBillOccurrenceEnum.PENDENTE);
        billOccurrenceRepository.save(occurrence);
    }

    private static ConflitoException jaPaga() {
        return new ConflitoException("Essa ocorrência já foi paga.");
    }
}
