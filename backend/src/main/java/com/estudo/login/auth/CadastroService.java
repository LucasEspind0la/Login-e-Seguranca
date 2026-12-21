package com.estudo.login.auth;

import com.estudo.login.usuario.Usuario;
import com.estudo.login.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CadastroService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void cadastrar(CadastroRequest req) {
        String email = req.email().trim().toLowerCase(Locale.ROOT);

        // Hash calculado SEMPRE, antes da checagem: a resposta leva o mesmo tempo
        // com e-mail novo ou já existente (evita descobrir contas pelo tempo de resposta).
        String hash = passwordEncoder.encode(req.senha());

        if (usuarios.existsByEmailIgnoreCase(email)) {
            // Não revelamos que o e-mail existe. No Passo 3 avisaremos o dono por e-mail.
            return;
        }
        usuarios.save(new Usuario(email, req.nome().trim(), hash));
    }
}
