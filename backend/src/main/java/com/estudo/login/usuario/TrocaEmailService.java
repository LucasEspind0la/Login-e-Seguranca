package com.estudo.login.usuario;

import com.estudo.login.config.AppProperties;
import com.estudo.login.email.EmailService;
import com.estudo.login.token.RefreshTokenService;
import com.estudo.login.token.TipoToken;
import com.estudo.login.token.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TrocaEmailService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final RefreshTokenService refreshTokenService;
    private final EmailService emailService;
    private final AppProperties props;

    // noRollbackFor: a falha na senha atual PRECISA ser contada, mesmo com a exceção
    @Transactional(noRollbackFor = PerfilException.class)
    public void solicitar(UUID id, String novoEmailInformado, String senhaAtual) {
        Usuario usuario = usuarios.findById(id).orElseThrow();
        Instant agora = Instant.now();

        if (usuario.estaBloqueado(agora)) {
            throw new PerfilException("Muitas tentativas. Aguarde alguns minutos e tente de novo.");
        }
        if (usuario.getSenhaHash() == null || !passwordEncoder.matches(senhaAtual, usuario.getSenhaHash())) {
            usuario.registrarFalhaDeLogin(agora, props.login().maxTentativas(), props.login().bloqueio());
            throw new PerfilException("Senha atual incorreta.");
        }

        String novoEmail = novoEmailInformado.trim().toLowerCase(Locale.ROOT);
        if (novoEmail.equals(usuario.getEmail())) {
            throw new PerfilException("Esse já é o e-mail da sua conta.");
        }

        if (usuarios.existsByEmailIgnoreCase(novoEmail)) {
            // Não revela que o e-mail já tem dono: quem é avisado é o dono dele
            emailService.enviarAvisoContaExistente(novoEmail);
            return;
        }

        usuario.solicitarTrocaEmail(novoEmail);
        String token = tokenService.gerarUnico(usuario, TipoToken.TROCAR_EMAIL,
                Duration.ofHours(props.verificacaoEmail().validadeHoras()));
        emailService.enviarConfirmacaoTrocaEmail(usuario, token); // para o e-mail NOVO
        emailService.enviarAvisoTrocaSolicitada(usuario);         // para o e-mail ATUAL
    }

    @Transactional
    public boolean confirmar(String token) {
        return tokenService.consumir(token, TipoToken.TROCAR_EMAIL)
                .map(usuario -> {
                    String novoEmail = usuario.getEmailPendente();
                    // Alguém pode ter se cadastrado com esse e-mail enquanto o link esperava
                    if (novoEmail == null || usuarios.existsByEmailIgnoreCase(novoEmail)) {
                        return false;
                    }
                    String emailAntigo = usuario.getEmail();
                    usuario.confirmarTrocaEmail();
                    refreshTokenService.revogarTodas(usuario); // o identificador de login mudou
                    emailService.enviarAvisoEmailAlterado(emailAntigo, usuario);
                    return true;
                })
                .orElse(false);
    }
}
