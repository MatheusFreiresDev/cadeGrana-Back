package com.bolsin.service;

import com.bolsin.entidades.Bill;
import com.bolsin.entidades.BillOccurrence;
import com.bolsin.entidades.User;
import com.bolsin.entidades.enums.StatusBillEnum;
import com.bolsin.repository.BillOccurrenceRepository;
import com.bolsin.repository.BillRepository;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class BillOccurrenceServiceTest {

    // Hoje é 30/01 e a conta vence dia 1: faltam 2 dias
    @ParameterizedTest
    @CsvSource({"1, false", "2, true", "28, true"})
    void geraContaDoMesSeguinteQuandoEntraNoPrazoDoAviso(int diasAntecedencia, boolean gera) {
        BillOccurrenceRepository occurrences = mock();
        BillRepository bills = mock();
        Clock clock = Clock.fixed(Instant.parse("2027-01-30T15:00:00Z"), ZoneId.of("America/Sao_Paulo"));
        User user = new User();
        user.setDiasAntecedencia(diasAntecedencia);
        Bill bill = new Bill();
        bill.setUser(user);
        bill.setStatus(StatusBillEnum.ATIVA);
        bill.setDiaVencimento(1);
        bill.setCreatedAt(LocalDateTime.parse("2027-01-15T10:00:00"));
        when(bills.findById(1L)).thenReturn(Optional.of(bill));

        new BillOccurrenceService(occurrences, bills, mock(), clock).gerarOcorrencias(1L);

        verify(occurrences, times(gera ? 1 : 0))
                .save(argThat((BillOccurrence o) -> o.getDueDate().equals(LocalDate.parse("2027-02-01"))));
        verify(occurrences, times(gera ? 1 : 0)).save(any());
    }
}
