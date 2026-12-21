package com.estudo.login.social;

import com.estudo.login.config.AppProperties;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** A pessoa cancelou no provedor, ou algo deu errado no caminho: volta para o login com um aviso. */
@Component
@RequiredArgsConstructor
public class LoginSocialFalhaHandler implements AuthenticationFailureHandler {

    private final AppProperties props;

    @Override
    public void onAuthenticationFailure(HttpServletRequest req, HttpServletResponse res, AuthenticationException e)
            throws IOException {
        res.sendRedirect(props.urlFrontend() + "/login?erro=social");
    }
}
