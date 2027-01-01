package com.bolsin.service;

import com.bolsin.Dto.NotificationResponseDTO;
import com.bolsin.Dto.UserResponseDTO;
import com.bolsin.entidades.Bill;
import com.bolsin.entidades.enums.StatusBillEnum;
import com.bolsin.entidades.enums.StatusBillOccurrenceEnum;
import com.bolsin.repository.BillOccurrenceRepository;
import com.bolsin.repository.BillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final UserService userService;
    private final BillRepository billRepository;
    private final BillOccurrenceRepository billOccurrenceRepository;
    private final BillOccurrenceService billOccurrenceService;
    private final Clock clock;

    @Transactional(readOnly = true)
    public List<NotificationResponseDTO> listar(Long userId) {
        LocalDate hoje = LocalDate.now(clock);
        LocalDate limite = hoje.plusDays(userService.buscar(userId).diasAntecedencia());
        return billOccurrenceRepository
                .findByBillUserIdAndBillStatusAndStatusAndDueDateLessThanEqualOrderByDueDate(
                        userId, StatusBillEnum.ATIVA, StatusBillOccurrenceEnum.PENDENTE, limite).stream()
                .map(o -> NotificationResponseDTO.from(o, hoje)).toList();
    }

    @Transactional
    public UserResponseDTO atualizarAntecedencia(Long userId, int dias) {
        UserResponseDTO user = userService.atualizarAntecedencia(userId, dias);
        // Um prazo maior pode alcançar contas do mês que vem que ainda não foram geradas
        billRepository.findByUserIdOrderByDiaVencimento(userId).stream()
                .map(Bill::getId).forEach(billOccurrenceService::gerarOcorrencias);
        return user;
    }
}
