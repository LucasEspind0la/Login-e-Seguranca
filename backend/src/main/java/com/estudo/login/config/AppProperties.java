package com.estudo.login.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.io.Resource;

import java.time.Duration;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
        String urlFrontend,
        String emailRemetente,
        VerificacaoEmail verificacaoEmail,
        Jwt jwt,
        RefreshToken refreshToken,
        Login login
) {
    public record VerificacaoEmail(int validadeHoras) {}
    public record Jwt(String emissor, Resource chavePrivada, Resource chavePublica, Duration validadeAccess) {}
    public record RefreshToken(Duration validade, boolean cookieSeguro) {}
    public record Login(int maxTentativas, Duration bloqueio) {}
}
