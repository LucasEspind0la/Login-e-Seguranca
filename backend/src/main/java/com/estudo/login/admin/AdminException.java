package com.estudo.login.admin;

/** Erro de regra do painel admin: a mensagem pode ser mostrada na tela. */
public class AdminException extends RuntimeException {
    public AdminException(String mensagem) {
        super(mensagem);
    }
}
