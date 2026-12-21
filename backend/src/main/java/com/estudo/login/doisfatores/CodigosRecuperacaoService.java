package com.estudo.login.doisfatores;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CodigosRecuperacaoService {

    // Sem 0/O, 1/I/L: evita confusao ao digitar um codigo anotado no papel
    private static final String ALFABETO = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private static final int QUANTIDADE = 10;
    private static final int TAMANHO = 8;

    private final CodigoRecuperacaoRepository repository;
    private final SecureRandom random = new SecureRandom();

    /** Apaga os antigos e gera novos. Os codigos em texto puro so existem nesta resposta. */
    @Transactional
    public List<String> gerarNovos(UUID usuarioId) {
        repository.apagarTodos(usuarioId);
        List<String> codigos = new ArrayList<>(QUANTIDADE);
        for (int i = 0; i < QUANTIDADE; i++) {
            String codigo = novoCodigo();
            codigos.add(codigo);
            repository.save(new CodigoRecuperacao(usuarioId, Hash.sha256(normalizar(codigo))));
        }
        return codigos;
    }

    @Transactional
    public boolean usar(UUID usuarioId, String codigo, Instant agora) {
        String normalizado = normalizar(codigo);
        if (normalizado.length() != TAMANHO) {
            return false;
        }
        return repository.findFirstByUsuarioIdAndCodigoHashAndUsadoEmIsNull(usuarioId, Hash.sha256(normalizado))
                .map(c -> {
                    c.usar(agora);
                    return true;
                })
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public long restantes(UUID usuarioId) {
        return repository.countByUsuarioIdAndUsadoEmIsNull(usuarioId);
    }

    @Transactional
    public void apagarTodos(UUID usuarioId) {
        repository.apagarTodos(usuarioId);
    }

    private String novoCodigo() {
        StringBuilder sb = new StringBuilder(TAMANHO + 1);
        for (int i = 0; i < TAMANHO; i++) {
            if (i == TAMANHO / 2) {
                sb.append('-');
            }
            sb.append(ALFABETO.charAt(random.nextInt(ALFABETO.length())));
        }
        return sb.toString();
    }

    /** Aceita "abcd-efgh", "ABCD EFGH" ou "ABCDEFGH". */
    static String normalizar(String codigo) {
        return codigo == null ? "" : codigo.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]", "");
    }
}
