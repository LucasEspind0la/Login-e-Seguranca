package com.estudo.login.auth;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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
        // Mesma resposta em qualquer caso: ninguém descobre quais e-mails têm conta
        return Map.of("mensagem",
                "Se este e-mail puder ser usado, você receberá as instruções para ativar a conta.");
    }
}
