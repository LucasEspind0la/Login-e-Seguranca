package com.estudo.login.social;

import com.estudo.login.usuario.StatusUsuario;
import com.estudo.login.usuario.Usuario;
import com.estudo.login.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LoginSocialService {

    private final UsuarioRepository usuarios;
    private final UsuarioProvedorRepository provedores;

    @Transactional
    public Usuario entrar(String provedor, String idNoProvedor, String email, boolean emailVerificado, String nome) {
        Optional<UsuarioProvedor> vinculo = provedores.findByProvedorAndIdNoProvedor(provedor, idNoProvedor);

        Usuario usuario;
        boolean vinculoNovo = vinculo.isEmpty();

        if (!vinculoNovo) {
            // Já entrou antes com esta conta do provedor
            usuario = vinculo.get().getUsuario();
        } else {
            // Primeira vez: só vincula ou cria se o provedor GARANTIR que o e-mail é da pessoa
            if (email == null || !emailVerificado) {
                throw new LoginSocialException("O provedor não confirmou o e-mail.");
            }
            String emailNormalizado = email.trim().toLowerCase(Locale.ROOT);
            usuario = usuarios.findByEmailIgnoreCase(emailNormalizado)
                    .orElseGet(() -> usuarios.save(new Usuario(emailNormalizado, nomeOuPadrao(nome, emailNormalizado), null)));
        }

        if (usuario.getStatus() == StatusUsuario.BLOQUEADO || usuario.getStatus() == StatusUsuario.EXCLUIDO) {
            throw new LoginSocialException("Conta bloqueada.");
        }

        if (vinculoNovo) {
            usuario.vincularLoginSocial();
            provedores.save(new UsuarioProvedor(usuario, provedor, idNoProvedor, usuario.getEmail()));
        }

        usuario.registrarLoginComSucesso(Instant.now());
        return usuario;
    }

    private static String nomeOuPadrao(String nome, String email) {
        String n = (nome == null || nome.isBlank()) ? email.substring(0, email.indexOf('@')) : nome.trim();
        return n.length() > 120 ? n.substring(0, 120) : n;
    }
}
