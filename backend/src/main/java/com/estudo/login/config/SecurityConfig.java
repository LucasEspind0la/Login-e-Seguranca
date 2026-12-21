package com.estudo.login.config;

import com.estudo.login.social.LoginSocialFalhaHandler;
import com.estudo.login.social.LoginSocialSucessoHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Map;

@Configuration
public class SecurityConfig {

    /**
     * Cadeia 1: só o login social. Usa uma sessão temporária para guardar o "state"
     * do OAuth2 enquanto a pessoa está na página do provedor (o handler descarta no fim).
     */
    @Bean
    @Order(1)
    SecurityFilterChain loginSocial(HttpSecurity http,
                                    LoginSocialSucessoHandler sucesso,
                                    LoginSocialFalhaHandler falha) throws Exception {
        http
            .securityMatcher("/oauth2/**", "/login/oauth2/**")
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
            .oauth2Login(oauth -> oauth.successHandler(sucesso).failureHandler(falha));
        return http.build();
    }

    /** Cadeia 2: o resto da API, sem sessão, protegida por JWT. */
    @Bean
    @Order(2)
    SecurityFilterChain api(HttpSecurity http) throws Exception {
        http
            // API stateless: o JWT vai no header (não é enviado automaticamente pelo navegador),
            // e o cookie de refresh é SameSite=Strict + path /api/auth. Por isso o CSRF fica desligado.
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.POST,
                        "/api/auth/cadastro", "/api/auth/verificar-email",
                        "/api/auth/login", "/api/auth/2fa", "/api/auth/refresh", "/api/auth/logout",
                        "/api/auth/esqueci-senha", "/api/auth/redefinir-senha",
                        "/api/auth/confirmar-troca-email").permitAll()
                .requestMatchers("/error").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN") // só ADMIN; o resto recebe 403
                .anyRequest().authenticated())
            .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(conversorDeJwt())));
        return http.build();
    }

    /** Lê o claim "papel" do JWT e transforma em permissão do Spring: "ADMIN" vira "ROLE_ADMIN". */
    private static JwtAuthenticationConverter conversorDeJwt() {
        JwtGrantedAuthoritiesConverter papeis = new JwtGrantedAuthoritiesConverter();
        papeis.setAuthoritiesClaimName("papel");
        papeis.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter conversor = new JwtAuthenticationConverter();
        conversor.setJwtGrantedAuthoritiesConverter(papeis);
        return conversor;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new DelegatingPasswordEncoder("argon2", Map.of(
                "argon2", Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8(),
                "bcrypt", new BCryptPasswordEncoder()));
    }
}
