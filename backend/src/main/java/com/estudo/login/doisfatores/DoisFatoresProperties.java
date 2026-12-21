package com.estudo.login.doisfatores;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "dois-fatores")
public record DoisFatoresProperties(String emissor, String chave) {
}
