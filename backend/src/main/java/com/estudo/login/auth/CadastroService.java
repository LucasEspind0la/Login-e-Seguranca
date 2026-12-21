package com.estudo.login.auth;

import com.estudo.login.config.AppProperties;
import com.estudo.login.email.EmailService;
import com.estudo.login.token.TipoToken;
import com.estudo.login.token.TokenService;
import com.estudo.login.usuario.Usuario;
import com.estudo.login.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CadastroService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final EmailService emailService;
    private final AppProperties props;

    @Transactional
    public void cadastrar(CadastroRequest req) {
        String email = req.email().trim().toLowerCase(Locale.ROOT);

        // Hash calculado SEMPRE: mesmo tempo de resposta com e-mail novo ou existente
        String hash = passwordEncoder.encode(req.senha());

        if (usuarios.existsByEmailIgnoreCase(email)) {
            emailService.enviarAvisoContaExistente(email); // o dono fica sabendo; o atacante não
            return;
        }

        Usuario usuario = usuarios.save(new Usuario(email, req.nome().trim(), hash));
        String token = tokenService.gerar(usuario, TipoToken.VERIFICACAO_EMAIL,
                Duration.ofHours(props.verificacaoEmail().validadeHoras()));
        emailService.enviarVerificacao(usuario, token);
    }

    @Transactional
    public boolean verificarEmail(String token) {
        return tokenService.consumir(token, TipoToken.VERIFICACAO_EMAIL)
                .map(usuario -> {
                    usuario.confirmarEmail(); // salvo automaticamente no fim da transação
                    return true;
                })
                .orElse(false);
    }
}
