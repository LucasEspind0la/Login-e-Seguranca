package com.estudo.login.doisfatores;

import com.estudo.login.usuario.Usuario;
import com.estudo.login.usuario.UsuarioRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DoisFatoresService {

    private final DoisFatoresRepository repository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final Totp totp;
    private final CifraSegredo cifra;
    private final QrCode qrCode;
    private final DoisFatoresProperties props;
    private final CodigosRecuperacaoService codigosRecuperacao;
    private final DoisFatoresEmail email;

    public record Inicio(String segredo, String otpauthUri, String qrCode) {
    }

    public record Status(boolean ativo, long codigosRestantes) {
    }

    @Transactional(readOnly = true)
    public boolean estaAtivo(UUID usuarioId) {
        return repository.findById(usuarioId).map(DoisFatores::isAtivo).orElse(false);
    }

    @Transactional(readOnly = true)
    public Status status(UUID usuarioId) {
        boolean ativo = estaAtivo(usuarioId);
        return new Status(ativo, ativo ? codigosRecuperacao.restantes(usuarioId) : 0);
    }

    /** Gera um segredo novo (ainda inativo). Chamar de novo substitui o anterior. */
    @Transactional
    public Inicio iniciar(UUID usuarioId, String senha) {
        Usuario usuario = carregar(usuarioId);
        conferirSenha(usuario, senha);

        var atual = repository.findById(usuarioId);
        if (atual.map(DoisFatores::isAtivo).orElse(false)) {
            throw new DoisFatoresException("A verificação em duas etapas já está ativa.");
        }

        String segredo = totp.novoSegredo();
        String cifrado = cifra.cifrar(segredo);
        DoisFatores registro = atual.orElseGet(() -> new DoisFatores(usuarioId, cifrado));
        registro.trocarSegredoPendente(cifrado);
        repository.save(registro);

        String uri = totp.uri(props.emissor(), usuario.getEmail(), segredo);
        return new Inicio(segredo, uri, qrCode.gerarPng(uri));
    }

    /** O primeiro codigo do app prova que o celular foi configurado. Devolve os codigos de recuperacao. */
    @Transactional
    public List<String> confirmar(UUID usuarioId, String codigo) {
        DoisFatores registro = repository.findById(usuarioId)
                .orElseThrow(() -> new DoisFatoresException("Inicie a ativação antes de confirmar."));
        if (registro.isAtivo()) {
            throw new DoisFatoresException("A verificação em duas etapas já está ativa.");
        }
        registro.ativar(validarCodigo(registro, codigo));
        List<String> codigos = codigosRecuperacao.gerarNovos(usuarioId);
        email.ativado(carregar(usuarioId));
        return codigos;
    }

    /** Gera novos codigos de recuperacao; os antigos deixam de valer. */
    @Transactional
    public List<String> regenerarCodigos(UUID usuarioId, String senha, String codigo) {
        Usuario usuario = carregar(usuarioId);
        conferirSenha(usuario, senha);
        DoisFatores registro = ativoOuErro(usuarioId);
        registro.registrarUso(validarCodigo(registro, codigo));
        List<String> codigos = codigosRecuperacao.gerarNovos(usuarioId);
        email.codigosGerados(usuario);
        return codigos;
    }

    /** Desligar exige senha e codigo: so quem tem os dois fatores pode remover a protecao. */
    @Transactional
    public void desativar(UUID usuarioId, String senha, String codigo) {
        Usuario usuario = carregar(usuarioId);
        conferirSenha(usuario, senha);
        DoisFatores registro = ativoOuErro(usuarioId);
        validarCodigo(registro, codigo);
        codigosRecuperacao.apagarTodos(usuarioId);
        repository.delete(registro);
        email.desativado(usuario);
    }

    private DoisFatores ativoOuErro(UUID usuarioId) {
        return repository.findById(usuarioId)
                .filter(DoisFatores::isAtivo)
                .orElseThrow(() -> new DoisFatoresException("A verificação em duas etapas não está ativa."));
    }

    private long validarCodigo(DoisFatores registro, String codigo) {
        String segredo = cifra.decifrar(registro.getSegredoCifrado());
        long passo = totp.validar(segredo, codigo, registro.getUltimoPasso());
        if (passo < 0) {
            throw new DoisFatoresException("Código inválido. Confira se o horário do celular está automático e tente de novo.");
        }
        return passo;
    }

    private Usuario carregar(UUID usuarioId) {
        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new DoisFatoresException("Usuário não encontrado."));
    }

    private void conferirSenha(Usuario usuario, String senha) {
        if (usuario.getSenhaHash() == null) {
            throw new DoisFatoresException("Sua conta entra pelo Google, que já tem a própria verificação em duas etapas.");
        }
        if (senha == null || !passwordEncoder.matches(senha, usuario.getSenhaHash())) {
            throw new DoisFatoresException("Senha incorreta.");
        }
    }
}
