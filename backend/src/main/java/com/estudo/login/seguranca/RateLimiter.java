package com.estudo.login.seguranca;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Limitador por "janela fixa": conta as requisições de cada chave (endpoint + IP)
 * dentro de uma janela de tempo. Passou do limite, bloqueia até a janela acabar.
 */
@Component
public class RateLimiter {

    // Imutável de propósito: o compute() do ConcurrentHashMap troca o objeto inteiro de forma atômica
    private record Contador(long inicioMs, long duracaoMs, int total) {
        boolean expirado(long agoraMs) {
            return agoraMs - inicioMs >= duracaoMs;
        }

        Contador maisUm() {
            return new Contador(inicioMs, duracaoMs, total + 1);
        }
    }

    public record Resultado(boolean permitido, long segundosParaLiberar) {}

    private final Map<String, Contador> contadores = new ConcurrentHashMap<>();

    public Resultado tentar(String chave, int limite, Duration janela) {
        long agora = System.currentTimeMillis();

        // compute() é atômico por chave: duas requisições simultâneas do mesmo IP não "furam" o limite
        Contador c = contadores.compute(chave, (k, atual) ->
                atual == null || atual.expirado(agora)
                        ? new Contador(agora, janela.toMillis(), 1)
                        : atual.maisUm());

        if (c.total() <= limite) {
            return new Resultado(true, 0);
        }
        long restanteMs = c.inicioMs() + c.duracaoMs() - agora;
        return new Resultado(false, Math.max(1, (restanteMs + 999) / 1000)); // arredonda para cima
    }

    @Scheduled(fixedRate = 5, timeUnit = TimeUnit.MINUTES)
    void limparExpirados() {
        long agora = System.currentTimeMillis();
        contadores.values().removeIf(c -> c.expirado(agora));
    }
}
