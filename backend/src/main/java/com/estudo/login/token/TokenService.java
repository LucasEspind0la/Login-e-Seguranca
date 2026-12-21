package com.estudo.login.token;

import com.estudo.login.usuario.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TokenService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private final TokenVerificacaoRepository tokens;

    /** Gera um token aleatório, salva SÓ o hash e devolve o token puro (que vai no e-mail). */
    @Transactional
    public String gerar(Usuario usuario, TipoToken tipo, Duration validade) {
        byte[] bytes = new byte[32]; // 256 bits: impossível de adivinhar
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        tokens.save(new TokenVerificacao(usuario, tipo, hash(token), Instant.now().plus(validade)));
        return token;
    }

    /** Invalida os tokens anteriores do mesmo tipo e gera um novo: só o link mais recente funciona. */
    @Transactional
    public String gerarUnico(Usuario usuario, TipoToken tipo, Duration validade) {
        tokens.invalidarAnteriores(usuario, tipo, Instant.now());
        return gerar(usuario, tipo, validade);
    }

    /** Usa o token: só funciona uma vez e dentro da validade. */
    @Transactional
    public Optional<Usuario> consumir(String token, TipoToken tipo) {
        Instant agora = Instant.now();
        return tokens.findByTokenHashAndTipo(hash(token), tipo)
                .filter(t -> t.isValido(agora))
                .map(t -> {
                    t.marcarComoUsado(agora);
                    return t.getUsuario();
                });
    }

    static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
