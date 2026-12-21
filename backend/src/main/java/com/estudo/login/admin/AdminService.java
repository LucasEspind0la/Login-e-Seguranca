package com.estudo.login.admin;

import com.estudo.login.config.AppProperties;
import com.estudo.login.email.EmailService;
import com.estudo.login.token.RefreshTokenService;
import com.estudo.login.token.TipoToken;
import com.estudo.login.token.TokenService;
import com.estudo.login.usuario.Papel;
import com.estudo.login.usuario.StatusUsuario;
import com.estudo.login.usuario.Usuario;
import com.estudo.login.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminService {

    private static final int TAMANHO_PAGINA = 20;

    private final UsuarioRepository usuarios;
    private final RefreshTokenService refreshTokenService;
    private final TokenService tokenService;
    private final EmailService emailService;
    private final AppProperties props;

    @Transactional(readOnly = true)
    public Page<Usuario> listar(String busca, int pagina) {
        String termo = busca == null ? "" : busca.trim();
        if (termo.length() > 100) {
            termo = termo.substring(0, 100);
        }
        PageRequest pageRequest = PageRequest.of(Math.max(pagina, 0), TAMANHO_PAGINA, Sort.by("criadoEm").descending());
        return usuarios.findByNomeContainingIgnoreCaseOrEmailContainingIgnoreCase(termo, termo, pageRequest);
    }

    @Transactional
    public Usuario bloquear(UUID adminId, UUID alvoId) {
        Usuario usuario = alvo(adminId, alvoId);
        usuario.bloquear();
        refreshTokenService.revogarTodas(usuario); // derruba a pessoa na hora
        return usuario;
    }

    @Transactional
    public Usuario desbloquear(UUID adminId, UUID alvoId) {
        Usuario usuario = alvo(adminId, alvoId);
        usuario.desbloquear();
        return usuario;
    }

    @Transactional
    public Usuario alterarPapel(UUID adminId, UUID alvoId, Papel papel) {
        Usuario usuario = alvo(adminId, alvoId);
        usuario.alterarPapel(papel);
        refreshTokenService.revogarTodas(usuario); // o papel novo vale no próximo login
        return usuario;
    }

    @Transactional
    public void reenviarVerificacao(UUID alvoId) {
        Usuario usuario = buscar(alvoId);
        if (usuario.isEmailVerificado() || usuario.getStatus() != StatusUsuario.PENDENTE) {
            throw new AdminException("Esta conta já está verificada.");
        }
        String token = tokenService.gerarUnico(usuario, TipoToken.VERIFICACAO_EMAIL,
                Duration.ofHours(props.verificacaoEmail().validadeHoras()));
        emailService.enviarVerificacao(usuario, token);
    }

    /** O admin não mexe na própria conta pelo painel: assim sempre sobra pelo menos um admin. */
    private Usuario alvo(UUID adminId, UUID alvoId) {
        if (adminId.equals(alvoId)) {
            throw new AdminException("Você não pode alterar a sua própria conta pelo painel.");
        }
        return buscar(alvoId);
    }

    private Usuario buscar(UUID id) {
        return usuarios.findById(id).orElseThrow(() -> new AdminException("Usuário não encontrado."));
    }
}
