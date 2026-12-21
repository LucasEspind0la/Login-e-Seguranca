package com.estudo.login.doisfatores;

public class SegundaEtapaInvalidaException extends RuntimeException {
    public SegundaEtapaInvalidaException() {
        super("Codigo invalido ou expirado.");
    }
}
