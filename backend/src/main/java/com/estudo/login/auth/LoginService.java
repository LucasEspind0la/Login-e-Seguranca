package com.estudo.login.auth;

import com.estudo.login.config.AppProperties;
import com.estudo.login.doisfatores.DoisFatoresService;
import com.estudo.login.usuario.Usuario;
import com.estudo.login.usuario.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;
import java.util.Optional;

@Service
public class LoginService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties props;
    private final DoisFatoresService doisFatores;
    private final String hashFalso; // para gastar o mesmo tempo quando o e-mail não existe

    public LoginService(UsuarioRepository usuarios, PasswordEncoder passwordEncoder, AppProperties props,
                        DoisFatoresService doisFatores) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
        this.props = props;
        this.doisFatores = doisFatores;
        this.hashFalso = passwordEncoder.encode("senha-que-nao-existe-de-verdade");
    }

    // noRollbackFor: a contagem de falhas PRECISA ser salva mesmo com a exceção
    @Transactional(noRollbackFor = CredenciaisInvalidasException.class)
    public Usuario autenticar(String emailInformado, String senha) {
        String email = emailInformado.trim().toLowerCase(Locale.ROOT);
        Instant agora = Instant.now();
        Optional<Usuario> encontrado = usuarios.findByEmailIgnoreCase(email);

        if (encontrado.isEmpty()) {
            passwordEncoder.matches(senha, hashFalso);
            throw new CredenciaisInvalidasException();
        }

        Usuario usuario = encontrado.get();

        if (usuario.estaBloqueado(agora) || usuario.getSenhaHash() == null) {
            passwordEncoder.matches(senha, hashFalso); // nem confere a senha de verdade
            throw new CredenciaisInvalidasException();
        }

        if (!passwordEncoder.matches(senha, usuario.getSenhaHash())) {
            usuario.registrarFalhaDeLogin(agora, props.login().maxTentativas(), props.login().bloqueio());
            throw new CredenciaisInvalidasException();
        }

        // Só chega aqui quem sabe a senha, então pode saber que falta confirmar o e-mail
        if (!usuario.isEmailVerificado()) {
            throw new EmailNaoVerificadoException();
        }

        // Com 2FA, o login só termina (e zera as falhas) depois do código certo.
        // Se zerasse aqui, um atacante com a senha alternaria senha/código sem nunca ser bloqueado.
        if (!doisFatores.estaAtivo(usuario.getId())) {
            usuario.registrarLoginComSucesso(agora);
        }
        return usuario;
    }
}
