package com.estudo.login.auth;

import com.estudo.login.config.AppProperties;
import com.estudo.login.email.EmailService;
import com.estudo.login.token.RefreshTokenService;
import com.estudo.login.token.TipoToken;
import com.estudo.login.token.TokenService;
import com.estudo.login.usuario.StatusUsuario;
import com.estudo.login.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class SenhaService {

    private final UsuarioRepository usuarios;
    private final TokenService tokenService;
    private final RefreshTokenService refreshTokenService;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties props;

    @Transactional
    public void solicitarRedefinicao(String emailInformado) {
        String email = emailInformado.trim().toLowerCase(Locale.ROOT);
        usuarios.findByEmailIgnoreCase(email)
                // conta banida ou excluída não recupera senha por e-mail
                .filter(u -> u.getStatus() != StatusUsuario.BLOQUEADO && u.getStatus() != StatusUsuario.EXCLUIDO)
                .ifPresent(u -> {
                    String token = tokenService.gerarUnico(u, TipoToken.REDEFINIR_SENHA, props.redefinirSenha().validade());
                    emailService.enviarRedefinicaoSenha(u, token);
                });
        // Se o e-mail não existe, não faz nada, e a resposta é a mesma
    }

    @Transactional
    public boolean redefinir(String token, String novaSenha) {
        return tokenService.consumir(token, TipoToken.REDEFINIR_SENHA)
                .map(usuario -> {
                    usuario.alterarSenha(passwordEncoder.encode(novaSenha));
                    refreshTokenService.revogarTodas(usuario); // derruba todas as sessões
                    emailService.enviarAvisoSenhaAlterada(usuario);
                    return true;
                })
                .orElse(false);
    }
}
