package com.bolsin.security;

import com.bolsin.exception.MuitasTentativasException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LimiteLoginTest {

    private static final Instant INICIO = Instant.parse("2027-01-01T12:00:00Z");

    private final Clock clock = mock(Clock.class);
    private final LimiteLogin limite = new LimiteLogin(clock);

    @Test
    void bloqueiaSoOEmailELiberaDepoisDaJanela() {
        when(clock.instant()).thenReturn(INICIO);
        tentar(10);
        when(clock.instant()).thenReturn(INICIO.plusSeconds(899));
        assertThatThrownBy(() -> tentar(1)).isInstanceOf(MuitasTentativasException.class);
        assertThatCode(() -> limite.tentar("outro@teste.com")).doesNotThrowAnyException();
        when(clock.instant()).thenReturn(INICIO.plusSeconds(900));
        assertThatCode(() -> tentar(10)).doesNotThrowAnyException();
    }

    @Test
    void acertarZeraAContagem() {
        when(clock.instant()).thenReturn(INICIO);
        tentar(10);
        limite.acertou("ana@teste.com");
        assertThatCode(() -> tentar(10)).doesNotThrowAnyException();
    }

    private void tentar(int vezes) {
        for (int i = 0; i < vezes; i++) {
            limite.tentar("ana@teste.com");
        }
    }
}
