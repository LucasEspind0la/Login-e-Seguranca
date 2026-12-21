package com.estudo.login.auth;

import com.estudo.login.token.RefreshInvalidoException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
@RequiredArgsConstructor
public class AuthExceptionHandler {

    private final RefreshCookie refreshCookie;

    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ResponseEntity<Map<String, String>> credenciaisInvalidas() {
        // Mesma mensagem para e-mail inexistente, senha errada ou conta bloqueada
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("mensagem", "E-mail ou senha inválidos."));
    }

    @ExceptionHandler(EmailNaoVerificadoException.class)
    public ResponseEntity<Map<String, String>> emailNaoVerificado() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("mensagem", "Confirme seu e-mail antes de entrar."));
    }

    @ExceptionHandler(RefreshInvalidoException.class)
    public ResponseEntity<Map<String, String>> refreshInvalido() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .header(HttpHeaders.SET_COOKIE, refreshCookie.limpar().toString())
                .body(Map.of("mensagem", "Sessão expirada. Faça login novamente."));
    }
}
