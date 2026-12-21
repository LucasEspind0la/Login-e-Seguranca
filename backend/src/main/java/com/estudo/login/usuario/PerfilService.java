package com.estudo.login.usuario;

import com.estudo.login.config.AppProperties;
import com.estudo.login.email.EmailService;
import com.estudo.login.token.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PerfilService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;
    private final EmailService emailService;
    private final AppProperties props;

    @Transactional
    public Usuario alterarNome(UUID id, String novoNome) {
        Usuario usuario = buscar(id);
        usuario.alterarNome(novoNome.trim());
        return usuario;
    }

    // noRollbackFor: a falha na senha atual PRECISA ser contada, mesmo com a exceção
    @Transactional(noRollbackFor = PerfilException.class)
    public Usuario alterarSenha(UUID id, String senhaAtual, String novaSenha) {
        Usuario usuario = buscar(id);
        Instant agora = Instant.now();

        if (usuario.estaBloqueado(agora)) {
            throw new PerfilException("Muitas tentativas. Aguarde alguns minutos e tente de novo.");
        }

        if (usuario.getSenhaHash() == null || !passwordEncoder.matches(senhaAtual, usuario.getSenhaHash())) {
            // Errar a senha atual conta como tentativa falha: a tela de perfil não vira atalho para força bruta
            usuario.registrarFalhaDeLogin(agora, props.login().maxTentativas(), props.login().bloqueio());
            throw new PerfilException("Senha atual incorreta.");
        }

        if (passwordEncoder.matches(novaSenha, usuario.getSenhaHash())) {
            throw new PerfilException("A nova senha precisa ser diferente da atual.");
        }

        usuario.alterarSenha(passwordEncoder.encode(novaSenha));
        refreshTokenService.revogarTodas(usuario); // desconecta todos os dispositivos
        emailService.enviarAvisoSenhaAlterada(usuario);
        return usuario;
    }

    private Usuario buscar(UUID id) {
        return usuarios.findById(id).orElseThrow();
    }
}
