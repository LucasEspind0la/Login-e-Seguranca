package com.estudo.login.auth;

import com.estudo.login.config.AppProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@RequiredArgsConstructor
public class RefreshCookie {

    public static final String NOME = "portao_refresh";
    private final AppProperties props;

    public ResponseCookie criar(String token) {
        return montar(token, props.refreshToken().validade());
    }

    public ResponseCookie limpar() {
        return montar("", Duration.ZERO);
    }

    private ResponseCookie montar(String valor, Duration validade) {
        return ResponseCookie.from(NOME, valor)
                .httpOnly(true)                              // JavaScript não lê (protege contra XSS)
                .secure(props.refreshToken().cookieSeguro()) // só HTTPS em produção
                .sameSite("Strict")                          // outro site não consegue enviar (protege contra CSRF)
                .path("/api/auth")                           // só vai para os endpoints de auth
                .maxAge(validade)
                .build();
    }
}
