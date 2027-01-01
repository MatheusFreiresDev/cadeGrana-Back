package com.bolsin.service;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.time.YearMonth;

import static org.assertj.core.api.Assertions.assertThat;

class VencimentoTest {

    @ParameterizedTest
    @CsvSource({
            "2027-01, 10, 2027-01-10",
            "2027-01, 31, 2027-01-31",
            "2027-04, 31, 2027-04-30",
            "2027-02, 30, 2027-02-28",
            "2028-02, 31, 2028-02-29"
    })
    void limitaAoUltimoDiaDoMes(YearMonth mes, int dia, LocalDate esperado) {
        assertThat(Vencimento.noMes(mes, dia)).isEqualTo(esperado);
    }
}
