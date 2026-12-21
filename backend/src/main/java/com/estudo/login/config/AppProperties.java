package com.estudo.login.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(String urlFrontend, String emailRemetente, VerificacaoEmail verificacaoEmail) {
    public record VerificacaoEmail(int validadeHoras) {}
}
