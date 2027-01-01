package com.bolsin.service;

import com.bolsin.entidades.enums.SeverityEnum;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class FinancialAnalysisServiceTest {

    @ParameterizedTest
    @CsvSource({"800, 1000, VERDE", "800.01, 1000, AMARELO", "1000, 1000, AMARELO", "1000.01, 1000, VERMELHO",
            "0, 0, VERDE", "1, 0, VERMELHO"})
    void classificaPelaRendaComprometida(BigDecimal previsao, BigDecimal renda, SeverityEnum esperada) {
        assertThat(FinancialAnalysisService.classificar(previsao, renda)).isEqualTo(esperada);
    }

    @ParameterizedTest
    @CsvSource({"-30, VERDE", "19, VERDE", "20, AMARELO", "49, AMARELO", "50, VERMELHO"})
    void classificaOAumento(BigDecimal variacao, SeverityEnum esperada) {
        assertThat(FinancialAnalysisService.severidadeDoAumento(variacao)).isEqualTo(esperada);
    }
}
