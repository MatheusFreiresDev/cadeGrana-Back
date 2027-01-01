package com.bolsin.service;

import com.bolsin.entidades.enums.StatusBillEnum;
import com.bolsin.repository.BillRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BillOccurrenceScheduler {

    private static final Logger log = LoggerFactory.getLogger(BillOccurrenceScheduler.class);

    private final BillRepository billRepository;
    private final BillOccurrenceService billOccurrenceService;

    // Também ao iniciar: na hospedagem gratuita o servidor costuma estar dormindo à meia-noite
    // Diária e não mensal: se o servidor estiver fora do ar no dia 1, o mês é gerado no dia seguinte
    @EventListener(ApplicationReadyEvent.class)
    @Scheduled(cron = "0 5 0 * * *", zone = "America/Sao_Paulo")
    public void gerarOcorrencias() {
        for (Long billId : billRepository.findIdsByStatus(StatusBillEnum.ATIVA)) {
            try {
                billOccurrenceService.gerarOcorrencias(billId);
            } catch (RuntimeException e) {
                log.error("Falha ao gerar a ocorrência da conta {}", billId, e);
            }
        }
    }
}
