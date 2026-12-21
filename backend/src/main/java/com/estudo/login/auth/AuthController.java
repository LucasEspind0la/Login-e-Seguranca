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
public class AuthController {

    private final CadastroService cadastroService;

    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String, String> cadastrar(@Valid @RequestBody CadastroRequest req) {
        cadastroService.cadastrar(req);
        return Map.of("mensagem",
                "Se este e-mail puder ser usado, você receberá as instruções para ativar a conta.");
    }

    @PostMapping("/verificar-email")
    public ResponseEntity<Map<String, String>> verificarEmail(@Valid @RequestBody VerificarEmailRequest req) {
        if (cadastroService.verificarEmail(req.token())) {
            return ResponseEntity.ok(Map.of("mensagem", "E-mail confirmado! Sua conta está ativa."));
        }
        return ResponseEntity.badRequest().body(Map.of("mensagem", "Link inválido ou expirado."));
    }
}
