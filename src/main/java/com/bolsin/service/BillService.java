package com.bolsin.service;

import com.bolsin.Dto.BillRequestDTO;
import com.bolsin.Dto.BillResponseDTO;
import com.bolsin.entidades.Bill;
import com.bolsin.entidades.enums.PeriodicidadeEnum;
import com.bolsin.entidades.enums.StatusBillEnum;
import com.bolsin.entidades.enums.StatusBillOccurrenceEnum;
import com.bolsin.exception.ConflitoException;
import com.bolsin.exception.RecursoNaoEncontradoException;
import com.bolsin.exception.RegraDeNegocioException;
import com.bolsin.repository.BillOccurrenceRepository;
import com.bolsin.repository.BillRepository;
import com.bolsin.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BillService {

    private final BillRepository billRepository;
    private final BillOccurrenceRepository billOccurrenceRepository;
    private final UserRepository userRepository;
    private final CategoryService categoryService;
    private final BillOccurrenceService billOccurrenceService;

    @Transactional(readOnly = true)
    public List<BillResponseDTO> listar(Long userId) {
        return billRepository.findByUserIdOrderByDiaVencimento(userId).stream().map(BillResponseDTO::from).toList();
    }

    @Transactional(readOnly = true)
    public BillResponseDTO buscar(Long id, Long userId) {
        return BillResponseDTO.from(buscarDoUsuario(id, userId));
    }

    @Transactional
    public BillResponseDTO criar(Long userId, BillRequestDTO dto) {
        Bill bill = new Bill();
        bill.setUser(userRepository.getReferenceById(userId));
        bill.setStatus(StatusBillEnum.ATIVA);
        preencher(bill, userId, dto);
        billRepository.save(bill);
        billOccurrenceService.gerarOcorrencias(bill.getId());
        return BillResponseDTO.from(bill);
    }

    /** Vale para as próximas ocorrências; as já geradas guardam o valor e a data de quando foram criadas. */
    @Transactional
    public BillResponseDTO atualizar(Long id, Long userId, BillRequestDTO dto) {
        Bill bill = buscarDoUsuario(id, userId);
        preencher(bill, userId, dto);
        return BillResponseDTO.from(bill);
    }

    @Transactional
    public BillResponseDTO alterarStatus(Long id, Long userId, StatusBillEnum status) {
        Bill bill = buscarDoUsuario(id, userId);
        bill.setStatus(status);
        billOccurrenceService.gerarOcorrencias(id);
        return BillResponseDTO.from(bill);
    }

    @Transactional
    public void excluir(Long id, Long userId) {
        Bill bill = buscarDoUsuario(id, userId);
        if (billOccurrenceRepository.existsByBillIdAndStatus(id, StatusBillOccurrenceEnum.PAGA)) {
            throw new ConflitoException("Essa conta já tem pagamentos. Inative a conta em vez de excluir.");
        }
        billOccurrenceRepository.deleteByBillId(id);
        billRepository.delete(bill);
    }

    private void preencher(Bill bill, Long userId, BillRequestDTO dto) {
        if (dto.periodicidade() != PeriodicidadeEnum.MENSAL) {
            throw new RegraDeNegocioException("Por enquanto só a periodicidade MENSAL é aceita.");
        }
        bill.setCategory(categoryService.buscarDoUsuario(dto.categoryId(), userId));
        bill.setNome(dto.nome());
        bill.setValor(dto.valor());
        bill.setDiaVencimento(dto.diaVencimento());
        bill.setPeriodicidade(dto.periodicidade());
    }

    private Bill buscarDoUsuario(Long id, Long userId) {
        return billRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conta não encontrada."));
    }
}
