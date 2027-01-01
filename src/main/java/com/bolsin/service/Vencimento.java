package com.bolsin.service;

import java.time.LocalDate;
import java.time.YearMonth;

public final class Vencimento {

    private Vencimento() {
    }

    /** Dia 31 em mês mais curto vence no último dia do mês. */
    public static LocalDate noMes(YearMonth mes, int diaVencimento) {
        return mes.atDay(Math.min(diaVencimento, mes.lengthOfMonth()));
    }
}
