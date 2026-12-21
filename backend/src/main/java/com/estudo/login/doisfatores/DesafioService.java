package com.estudo.login.doisfatores;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DesafioService {

    public static final Duration VALIDADE = Duration.ofMinutes(5);

    private final Desafio2faRepository repository;
    private final SecureRandom random = new SecureRandom();

    /** Devolve o desafio em texto puro; no banco fica so o hash. */
    @Transactional
    public String criar(UUID usuarioId) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String bruto = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        repository.save(new Desafio2fa(usuarioId, Hash.sha256(bruto), Instant.now().plus(VALIDADE)));
        return bruto;
    }
}
