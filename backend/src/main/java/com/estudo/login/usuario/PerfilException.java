package com.estudo.login.usuario;

/** Erro de regra do perfil: a mensagem pode ser mostrada ao usuário. */
public class PerfilException extends RuntimeException {
    public PerfilException(String mensagem) {
        super(mensagem);
    }
}
