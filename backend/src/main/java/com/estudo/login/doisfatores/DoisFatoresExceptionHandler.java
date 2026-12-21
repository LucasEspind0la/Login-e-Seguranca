package com.estudo.login.doisfatores;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
class DoisFatoresExceptionHandler {

    @ExceptionHandler(DoisFatoresException.class)
    ResponseEntity<Map<String, String>> tratar(DoisFatoresException e) {
        return ResponseEntity.badRequest().body(Map.of("mensagem", e.getMessage()));
    }

    @ExceptionHandler(SegundaEtapaInvalidaException.class)
    ResponseEntity<Map<String, String>> tratarSegundaEtapa(SegundaEtapaInvalidaException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("mensagem", "Código inválido ou expirado."));
    }
}
