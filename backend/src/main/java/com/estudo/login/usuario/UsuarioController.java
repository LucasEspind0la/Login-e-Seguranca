package com.estudo.login.usuario;

import com.estudo.login.auth.JwtService;
import com.estudo.login.auth.RefreshCookie;
import com.estudo.login.auth.TokenResponse;
import com.estudo.login.config.AppProperties;
import com.estudo.login.token.RefreshTokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioRepository usuarios;
    private final PerfilService perfilService;
    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;
    private final RefreshCookie refreshCookie;
    private final AppProperties props;

    public record MeResponse(UUID id, String nome, String email, boolean emailVerificado,
                             Instant ultimoLoginEm, Papel papel) {
        static MeResponse de(Usuario u) {
            return new MeResponse(u.getId(), u.getNome(), u.getEmail(), u.isEmailVerificado(),
                    u.getUltimoLoginEm(), u.getPapel());
        }
    }

    @GetMapping("/me")
    public MeResponse me(@AuthenticationPrincipal Jwt jwt) {
        return MeResponse.de(usuarios.findById(id(jwt)).orElseThrow());
    }

    @PutMapping("/me/nome")
    public MeResponse alterarNome(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AlterarNomeRequest req) {
        return MeResponse.de(perfilService.alterarNome(id(jwt), req.nome()));
    }

    @PutMapping("/me/senha")
    public ResponseEntity<TokenResponse> alterarSenha(@AuthenticationPrincipal Jwt jwt,
                                                      @Valid @RequestBody AlterarSenhaRequest req,
                                                      HttpServletRequest http) {
        Usuario usuario = perfilService.alterarSenha(id(jwt), req.senhaAtual(), req.novaSenha());

        // Todas as sessões caíram: este dispositivo ganha uma sessão nova para continuar logado
        String refresh = refreshTokenService.emitir(usuario, UUID.randomUUID(), http.getRemoteAddr(), userAgent(http));
        TokenResponse corpo = new TokenResponse(
                jwtService.gerarAccessToken(usuario), "Bearer", props.jwt().validadeAccess().toSeconds());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshCookie.criar(refresh).toString())
                .body(corpo);
    }

    @ExceptionHandler(PerfilException.class)
    public ResponseEntity<Map<String, String>> erroDePerfil(PerfilException e) {
        return ResponseEntity.badRequest().body(Map.of("mensagem", e.getMessage()));
    }

    private static UUID id(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    private static String userAgent(HttpServletRequest http) {
        String ua = http.getHeader(HttpHeaders.USER_AGENT);
        return ua == null ? null : ua.substring(0, Math.min(ua.length(), 255));
    }
}
