package com.estudo.login.doisfatores;

import com.estudo.login.config.AppProperties;
import com.estudo.login.usuario.Usuario;
import com.estudo.login.usuario.UsuarioRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SegundaEtapaService {

    private final Desafio2faRepository desafios;
    private final DoisFatoresRepository doisFatores;
    private final UsuarioRepository usuarios;
    private final CodigosRecuperacaoService codigosRecuperacao;
    private final Totp totp;
    private final CifraSegredo cifra;
    private final DoisFatoresEmail email;
    private final AppProperties props;

    // noRollbackFor: a falha precisa ficar gravada (contador de bloqueio)
    @Transactional(noRollbackFor = SegundaEtapaInvalidaException.class)
    public Usuario concluir(String desafioBruto, String codigoBruto) {
        Instant agora = Instant.now();

        Desafio2fa desafio = desafios.findByTokenHash(Hash.sha256(desafioBruto))
                .filter(d -> d.valido(agora))
                .orElseThrow(SegundaEtapaInvalidaException::new);

        Usuario usuario = usuarios.findById(desafio.getUsuarioId())
                .orElseThrow(SegundaEtapaInvalidaException::new);

        if (usuario.estaBloqueado(agora)) {
            desafio.usar(agora);
            throw new SegundaEtapaInvalidaException();
        }

        DoisFatores registro = doisFatores.findById(usuario.getId())
                .filter(DoisFatores::isAtivo)
                .orElseThrow(SegundaEtapaInvalidaException::new);

        String codigo = codigoBruto.trim();
        if (codigo.matches("\\d{6}")) {
            String segredo = cifra.decifrar(registro.getSegredoCifrado());
            long passo = totp.validar(segredo, codigo, registro.getUltimoPasso());
            if (passo < 0) {
                throw falha(usuario, desafio, agora);
            }
            registro.registrarUso(passo);
        } else {
            if (!codigosRecuperacao.usar(usuario.getId(), codigo, agora)) {
                throw falha(usuario, desafio, agora);
            }
            email.codigoRecuperacaoUsado(usuario, codigosRecuperacao.restantes(usuario.getId()));
        }

        desafio.usar(agora);
        // So agora o login conta como sucesso (e zera o contador de falhas)
        usuario.registrarLoginComSucesso(agora);
        return usuario;
    }

    private SegundaEtapaInvalidaException falha(Usuario usuario, Desafio2fa desafio, Instant agora) {
        usuario.registrarFalhaDeLogin(agora, props.login().maxTentativas(), props.login().bloqueio());
        if (usuario.estaBloqueado(agora)) {
            desafio.usar(agora); // conta bloqueada: o desafio morre junto
        }
        return new SegundaEtapaInvalidaException();
    }
}
