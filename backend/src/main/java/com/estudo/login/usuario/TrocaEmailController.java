package com.estudo.login.usuario;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class TrocaEmailController {

    private final TrocaEmailService trocaEmailService;

    /** Logado: pede a troca. */
    @PutMapping("/api/usuarios/me/email")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String, String> solicitar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody TrocarEmailRequest req) {
        trocaEmailService.solicitar(UUID.fromString(jwt.getSubject()), req.novoEmail(), req.senhaAtual());
        return Map.of("mensagem",
                "Enviamos um link para o novo e-mail. A troca só vale depois da confirmação.");
    }

    /** Público: o link do e-mail pode ser aberto em qualquer dispositivo. */
    @PostMapping("/api/auth/confirmar-troca-email")
    public ResponseEntity<Map<String, String>> confirmar(@Valid @RequestBody ConfirmarTrocaEmailRequest req) {
        if (trocaEmailService.confirmar(req.token())) {
            return ResponseEntity.ok(Map.of("mensagem", "E-mail alterado. Entre de novo com o novo e-mail."));
        }
        return ResponseEntity.badRequest().body(Map.of("mensagem", "Link inválido ou expirado."));
    }

    @ExceptionHandler(PerfilException.class)
    public ResponseEntity<Map<String, String>> erroDePerfil(PerfilException e) {
        return ResponseEntity.badRequest().body(Map.of("mensagem", e.getMessage()));
    }
}
