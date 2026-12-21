package com.estudo.login.auth;

public record TokenResponse(String accessToken, String tipo, long expiraEmSegundos) {}
