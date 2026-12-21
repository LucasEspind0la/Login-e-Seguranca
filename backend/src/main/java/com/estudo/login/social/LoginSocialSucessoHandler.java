package com.estudo.login.social;

import com.estudo.login.auth.RefreshCookie;
import com.estudo.login.config.AppProperties;
import com.estudo.login.token.RefreshTokenService;
import com.estudo.login.usuario.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

/** O provedor confirmou quem é a pessoa: cria a sessão do Portão (cookie de refresh) e volta ao Angular. */
@Component
@RequiredArgsConstructor
public class LoginSocialSucessoHandler implements AuthenticationSuccessHandler {

    private final LoginSocialService loginSocialService;
    private final RefreshTokenService refreshTokenService;
    private final RefreshCookie refreshCookie;
    private final AppProperties props;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest req, HttpServletResponse res, Authentication auth)
            throws IOException {
        OAuth2AuthenticationToken token = (OAuth2AuthenticationToken) auth;
        OAuth2User perfil = token.getPrincipal();
        Map<String, Object> dados = perfil.getAttributes();

        String destino;
        try {
            Usuario usuario = loginSocialService.entrar(
                    token.getAuthorizedClientRegistrationId(),   // "google"
                    perfil.getName(),                            // ID fixo da pessoa no provedor
                    (String) dados.get("email"),
                    Boolean.TRUE.equals(dados.get("email_verified")),
                    (String) dados.get("name"));

            String refresh = refreshTokenService.emitir(usuario, UUID.randomUUID(), req.getRemoteAddr(), userAgent(req));
            res.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.criar(refresh).toString());
            destino = props.urlFrontend() + "/inicio";
        } catch (LoginSocialException e) {
            destino = props.urlFrontend() + "/login?erro=social";
        } finally {
            // A sessão só existia para guardar o "state" do OAuth2 durante a ida ao provedor
            HttpSession sessao = req.getSession(false);
            if (sessao != null) {
                sessao.invalidate();
            }
            SecurityContextHolder.clearContext();
        }
        res.sendRedirect(destino);
    }

    private static String userAgent(HttpServletRequest req) {
        String ua = req.getHeader(HttpHeaders.USER_AGENT);
        return ua == null ? null : ua.substring(0, Math.min(ua.length(), 255));
    }
}
