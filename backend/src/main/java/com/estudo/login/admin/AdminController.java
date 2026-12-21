package com.estudo.login.admin;

import com.estudo.login.usuario.Papel;
import com.estudo.login.usuario.StatusUsuario;
import com.estudo.login.usuario.Usuario;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Tudo aqui exige o papel ADMIN (regra no SecurityConfig: /api/admin/**). */
@RestController
@RequestMapping("/api/admin/usuarios")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    public record UsuarioAdmin(UUID id, String nome, String email, StatusUsuario status, Papel papel,
                               boolean emailVerificado, Instant ultimoLoginEm, Instant criadoEm) {
        static UsuarioAdmin de(Usuario u) {
            return new UsuarioAdmin(u.getId(), u.getNome(), u.getEmail(), u.getStatus(), u.getPapel(),
                    u.isEmailVerificado(), u.getUltimoLoginEm(), u.getCriadoEm());
        }
    }

    public record Pagina(List<UsuarioAdmin> itens, int pagina, int totalPaginas, long total) {}

    public record AlterarPapelRequest(@NotNull Papel papel) {}

    @GetMapping
    public Pagina listar(@RequestParam(defaultValue = "") String busca,
                         @RequestParam(defaultValue = "0") int pagina) {
        Page<Usuario> resultado = adminService.listar(busca, pagina);
        return new Pagina(
                resultado.getContent().stream().map(UsuarioAdmin::de).toList(),
                resultado.getNumber(), resultado.getTotalPages(), resultado.getTotalElements());
    }

    @PutMapping("/{id}/bloquear")
    public UsuarioAdmin bloquear(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return UsuarioAdmin.de(adminService.bloquear(adminId(jwt), id));
    }

    @PutMapping("/{id}/desbloquear")
    public UsuarioAdmin desbloquear(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return UsuarioAdmin.de(adminService.desbloquear(adminId(jwt), id));
    }

    @PutMapping("/{id}/papel")
    public UsuarioAdmin alterarPapel(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                     @Valid @RequestBody AlterarPapelRequest req) {
        return UsuarioAdmin.de(adminService.alterarPapel(adminId(jwt), id, req.papel()));
    }

    @PostMapping("/{id}/reenviar-verificacao")
    public Map<String, String> reenviarVerificacao(@PathVariable UUID id) {
        adminService.reenviarVerificacao(id);
        return Map.of("mensagem", "E-mail de verificação reenviado.");
    }

    @ExceptionHandler(AdminException.class)
    public ResponseEntity<Map<String, String>> erroDoAdmin(AdminException e) {
        return ResponseEntity.badRequest().body(Map.of("mensagem", e.getMessage()));
    }

    private static UUID adminId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
