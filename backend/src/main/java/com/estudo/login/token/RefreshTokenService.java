package com.estudo.login.token;

import com.estudo.login.config.AppProperties;
import com.estudo.login.usuario.StatusUsuario;
import com.estudo.login.usuario.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private final RefreshTokenRepository tokens;
    private final AppProperties props;

    public record Rotacao(Usuario usuario, String novoToken) {}

    @Transactional
    public String emitir(Usuario usuario, UUID familiaId, String ip, String userAgent) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        Instant expira = Instant.now().plus(props.refreshToken().validade());
        tokens.save(new RefreshToken(usuario, familiaId, TokenService.hash(token), expira, ip, userAgent));
        return token;
    }

    // noRollbackFor: se der erro, a revogação da família PRECISA ficar salva no banco
    @Transactional(noRollbackFor = RefreshInvalidoException.class)
    public Rotacao rotacionar(String token, String ip, String userAgent) {
        Instant agora = Instant.now();
        RefreshToken atual = tokens.findByTokenHash(TokenService.hash(token))
                .orElseThrow(RefreshInvalidoException::new);

        if (atual.getUsadoEm() != null) {
            // Token já trocado sendo usado de novo: alguém copiou. Derruba a sessão inteira.
            tokens.revogarFamilia(atual.getFamiliaId(), agora);
            throw new RefreshInvalidoException();
        }

        Usuario usuario = atual.getUsuario();
        if (!atual.isAtivo(agora) || usuario.getStatus() != StatusUsuario.ATIVO) {
            throw new RefreshInvalidoException();
        }

        atual.marcarComoUsado(agora);
        return new Rotacao(usuario, emitir(usuario, atual.getFamiliaId(), ip, userAgent));
    }

    @Transactional
    public void revogar(String token) {
        tokens.findByTokenHash(TokenService.hash(token))
                .ifPresent(t -> tokens.revogarFamilia(t.getFamiliaId(), Instant.now()));
    }

    /** Derruba todas as sessões do usuário (todas as famílias). */
    @Transactional
    public void revogarTodas(Usuario usuario) {
        tokens.revogarTodasDoUsuario(usuario.getId(), Instant.now());
    }
}
