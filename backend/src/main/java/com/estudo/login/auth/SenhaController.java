package com.estudo.login.auth;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class SenhaController {

    private final SenhaService senhaService;

    @PostMapping("/esqueci-senha")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String, String> esqueciSenha(@Valid @RequestBody EsqueciSenhaRequest req) {
        senhaService.solicitarRedefinicao(req.email());
        return Map.of("mensagem",
                "Se existir uma conta com este e-mail, você receberá um link para redefinir a senha.");
    }

    @PostMapping("/redefinir-senha")
    public ResponseEntity<Map<String, String>> redefinirSenha(@Valid @RequestBody RedefinirSenhaRequest req) {
        if (senhaService.redefinir(req.token(), req.novaSenha())) {
            return ResponseEntity.ok(Map.of("mensagem", "Senha alterada. Faça login com a nova senha."));
        }
        return ResponseEntity.badRequest().body(Map.of("mensagem", "Link inválido ou expirado."));
    }
}
