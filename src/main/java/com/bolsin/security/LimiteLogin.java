package com.bolsin.security;

import com.bolsin.exception.MuitasTentativasException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Até 10 tentativas de login por email a cada 15 minutos. Acertar a senha zera a contagem.
 * shortcut: fica na memória e conta só por email, trocar por limite no banco ou no proxy se houver mais de um servidor
 */
@Component
@RequiredArgsConstructor
public class LimiteLogin {

    private static final int MAXIMO = 10;
    private static final Duration JANELA = Duration.ofMinutes(15);

    private record Tentativas(Instant inicio, int total) {
    }

    private final Clock clock;
    private final Map<String, Tentativas> porEmail = new LinkedHashMap<>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Tentativas> maisAntiga) {
            return size() > 10_000; // emails inventados não podem esgotar a memória
        }
    };

    /** Conta antes de conferir a senha, para que tentativas simultâneas não passem do limite. */
    public synchronized void tentar(String email) {
        Instant agora = clock.instant();
        Tentativas atual = porEmail.get(email);
        if (atual == null || !agora.isBefore(atual.inicio().plus(JANELA))) {
            porEmail.remove(email);
            porEmail.put(email, new Tentativas(agora, 1));
        } else if (atual.total() >= MAXIMO) {
            throw new MuitasTentativasException("Muitas tentativas de login. Espere 15 minutos e tente de novo.");
        } else {
            porEmail.put(email, new Tentativas(atual.inicio(), atual.total() + 1));
        }
    }

    public synchronized void acertou(String email) {
        porEmail.remove(email);
    }
}
