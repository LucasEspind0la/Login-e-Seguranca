package com.estudo.login.doisfatores;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
class DoisFatoresExceptionHandler {

    @ExceptionHandler(DoisFatoresException.class)
    ResponseEntity<Map<String, String>> tratar(DoisFatoresException e) {
        return ResponseEntity.badRequest().body(Map.of("mensagem", e.getMessage()));
    }
}
