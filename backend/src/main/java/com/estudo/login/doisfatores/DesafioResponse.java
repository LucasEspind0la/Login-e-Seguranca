package com.estudo.login.doisfatores;

/** Resposta do login quando falta o codigo: nao contem nenhum token de acesso. */
public record DesafioResponse(boolean doisFatores, String desafio, long expiraEm) {
}
