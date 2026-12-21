package com.estudo.login.usuario;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "usuarios")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(name = "senha_hash")
    private String senhaHash; // null quando a conta vier só de login social (Fase 4)

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(name = "email_verificado", nullable = false)
    private boolean emailVerificado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusUsuario status = StatusUsuario.PENDENTE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Papel papel = Papel.USER;

    @Column(name = "tentativas_falhas", nullable = false)
    private int tentativasFalhas;

    @Column(name = "bloqueado_ate")
    private Instant bloqueadoAte;

    @Column(name = "ultimo_login_em")
    private Instant ultimoLoginEm;

    @Column(name = "email_pendente", length = 254)
    private String emailPendente; // novo e-mail aguardando confirmação

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm;

    @Version
    private long versao;

    public Usuario(String email, String nome, String senhaHash) {
        this.email = email;
        this.nome = nome;
        this.senhaHash = senhaHash;
    }

    public void confirmarEmail() {
        emailVerificado = true;
        if (status == StatusUsuario.PENDENTE) {
            status = StatusUsuario.ATIVO; // conta bloqueada continua bloqueada
        }
    }

    public boolean estaBloqueado(Instant agora) {
        return status == StatusUsuario.BLOQUEADO || status == StatusUsuario.EXCLUIDO
                || (bloqueadoAte != null && agora.isBefore(bloqueadoAte));
    }

    public void registrarFalhaDeLogin(Instant agora, int maxTentativas, Duration bloqueio) {
        tentativasFalhas++;
        if (tentativasFalhas >= maxTentativas) {
            bloqueadoAte = agora.plus(bloqueio);
            tentativasFalhas = 0;
        }
    }

    public void registrarLoginComSucesso(Instant agora) {
        tentativasFalhas = 0;
        bloqueadoAte = null;
        ultimoLoginEm = agora;
    }

    public void alterarSenha(String novoHash) {
        senhaHash = novoHash;
        tentativasFalhas = 0;
        bloqueadoAte = null; // quem provou ser o dono do e-mail não fica preso no bloqueio temporário
        confirmarEmail();    // usar o link do e-mail também prova que o e-mail é dele
    }

    public void alterarNome(String novoNome) {
        nome = novoNome;
    }

    public void solicitarTrocaEmail(String novoEmail) {
        emailPendente = novoEmail;
    }

    public void confirmarTrocaEmail() {
        email = emailPendente;
        emailPendente = null;
        emailVerificado = true; // o link chegou no e-mail novo: ele está verificado
    }

    /**
     * Primeira entrada por Google ou GitHub. Se a conta nunca confirmou o e-mail, a senha
     * cadastrada nela é descartada: quem criou essa senha pode não ser o dono do e-mail.
     */
    public void vincularLoginSocial() {
        if (!emailVerificado) {
            senhaHash = null;
        }
        confirmarEmail();
    }

    // --- Administração ---

    public void bloquear() {
        status = StatusUsuario.BLOQUEADO;
    }

    public void desbloquear() {
        status = emailVerificado ? StatusUsuario.ATIVO : StatusUsuario.PENDENTE;
        tentativasFalhas = 0;
        bloqueadoAte = null;
    }

    public void alterarPapel(Papel novoPapel) {
        papel = novoPapel;
    }

    @PrePersist
    void aoCriar() {
        criadoEm = atualizadoEm = Instant.now();
    }

    @PreUpdate
    void aoAtualizar() {
        atualizadoEm = Instant.now();
    }
}
