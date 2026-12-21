package com.estudo.login.usuario;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioRepository usuarios;

    public record MeResponse(UUID id, String nome, String email, boolean emailVerificado, Instant ultimoLoginEm) {}

    @GetMapping("/me")
    public MeResponse me(@AuthenticationPrincipal Jwt jwt) {
        Usuario u = usuarios.findById(UUID.fromString(jwt.getSubject())).orElseThrow();
        return new MeResponse(u.getId(), u.getNome(), u.getEmail(), u.isEmailVerificado(), u.getUltimoLoginEm());
    }
}
