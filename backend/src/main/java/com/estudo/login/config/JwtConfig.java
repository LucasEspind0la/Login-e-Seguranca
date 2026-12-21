package com.estudo.login.config;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.oauth2.jwt.*;

import java.io.IOException;
import java.io.InputStream;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

@Configuration
public class JwtConfig {

    @Bean
    RSAPublicKey chavePublica(AppProperties props) throws IOException {
        try (InputStream in = props.jwt().chavePublica().getInputStream()) {
            return RsaKeyConverters.x509().convert(in);
        }
    }

    @Bean
    RSAPrivateKey chavePrivada(AppProperties props) throws IOException {
        try (InputStream in = props.jwt().chavePrivada().getInputStream()) {
            return RsaKeyConverters.pkcs8().convert(in);
        }
    }

    @Bean
    JwtEncoder jwtEncoder(RSAPublicKey publica, RSAPrivateKey privada) {
        RSAKey jwk = new RSAKey.Builder(publica).privateKey(privada).keyID("portao-1").build();
        return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(jwk)));
    }

    @Bean
    JwtDecoder jwtDecoder(RSAPublicKey publica, AppProperties props) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey(publica).build();
        // Além da assinatura e da expiração, só aceita tokens emitidos pelo Portão
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(props.jwt().emissor()));
        return decoder;
    }
}
