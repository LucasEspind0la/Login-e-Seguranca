package com.estudo.login.auth;

import com.estudo.login.config.AppProperties;
import com.estudo.login.token.RefreshInvalidoException;
import com.estudo.login.token.RefreshTokenService;
import com.estudo.login.usuario.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final CadastroService cadastroService;
    private final LoginService loginService;
    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;
    private final RefreshCookie refreshCookie;
    private final AppProperties props;

    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String, String> cadastrar(@Valid @RequestBody CadastroRequest req) {
        cadastroService.cadastrar(req);
        return Map.of("mensagem",
                "Se este e-mail puder ser usado, você receberá as instruções para ativar a conta.");
    }

    @PostMapping("/verificar-email")
    public ResponseEntity<Map<String, String>> verificarEmail(@Valid @RequestBody VerificarEmailRequest req) {
        if (cadastroService.verificarEmail(req.token())) {
            return ResponseEntity.ok(Map.of("mensagem", "E-mail confirmado! Sua conta está ativa."));
        }
        return ResponseEntity.badRequest().body(Map.of("mensagem", "Link inválido ou expirado."));
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest req, HttpServletRequest http) {
        Usuario usuario = loginService.autenticar(req.email(), req.senha());
        // Cada login começa uma "família" nova de refresh tokens (= uma sessão/dispositivo)
        String refresh = refreshTokenService.emitir(usuario, UUID.randomUUID(), ip(http), userAgent(http));
        return respostaComTokens(usuario, refresh);
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(
            @CookieValue(name = RefreshCookie.NOME, required = false) String refresh,
            HttpServletRequest http) {
        if (refresh == null || refresh.isBlank()) {
            throw new RefreshInvalidoException();
        }
        RefreshTokenService.Rotacao rotacao = refreshTokenService.rotacionar(refresh, ip(http), userAgent(http));
        return respostaComTokens(rotacao.usuario(), rotacao.novoToken());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@CookieValue(name = RefreshCookie.NOME, required = false) String refresh) {
        if (refresh != null && !refresh.isBlank()) {
            refreshTokenService.revogar(refresh);
        }
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, refreshCookie.limpar().toString())
                .build();
    }

    private ResponseEntity<TokenResponse> respostaComTokens(Usuario usuario, String refresh) {
        TokenResponse corpo = new TokenResponse(
                jwtService.gerarAccessToken(usuario), "Bearer", props.jwt().validadeAccess().toSeconds());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshCookie.criar(refresh).toString())
                .body(corpo);
    }

    private static String ip(HttpServletRequest http) {
        return http.getRemoteAddr();
    }

    private static String userAgent(HttpServletRequest http) {
        String ua = http.getHeader(HttpHeaders.USER_AGENT);
        return ua == null ? null : ua.substring(0, Math.min(ua.length(), 255));
    }
}
