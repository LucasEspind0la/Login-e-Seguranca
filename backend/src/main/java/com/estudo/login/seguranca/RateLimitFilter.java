package com.estudo.login.seguranca;

import com.estudo.login.config.AppProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10) // roda antes do Spring Security
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private final RateLimiter rateLimiter;
    private final AppProperties props;

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {

        AppProperties.Regra regra = regraPara(req);
        if (regra != null) {
            String chave = req.getRequestURI() + "|" + req.getRemoteAddr();
            RateLimiter.Resultado resultado = rateLimiter.tentar(chave, regra.limite(), regra.janela());

            if (!resultado.permitido()) {
                res.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                res.setHeader("Retry-After", String.valueOf(resultado.segundosParaLiberar()));
                res.setContentType("application/json;charset=UTF-8");
                res.getWriter().write(
                        "{\"mensagem\":\"Muitas tentativas. Aguarde alguns instantes e tente novamente.\"}");
                return; // não chama o resto da cadeia: a requisição para aqui
            }
        }
        chain.doFilter(req, res);
    }

    private AppProperties.Regra regraPara(HttpServletRequest req) {
        if (!"POST".equals(req.getMethod())) {
            return null;
        }
        AppProperties.RateLimit rl = props.rateLimit();
        return switch (req.getRequestURI()) {
            case "/api/auth/login" -> rl.login();
            case "/api/auth/cadastro" -> rl.cadastro();
            case "/api/auth/verificar-email" -> rl.verificarEmail();
            case "/api/auth/confirmar-troca-email" -> rl.verificarEmail();
            case "/api/auth/refresh" -> rl.refresh();
            case "/api/auth/esqueci-senha" -> rl.esqueciSenha();
            case "/api/auth/redefinir-senha" -> rl.redefinirSenha();
            default -> null; // outros endpoints não têm limite
        };
    }
}
