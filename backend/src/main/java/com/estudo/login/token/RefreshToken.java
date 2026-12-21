package com.estudo.login.token;

import com.estudo.login.usuario.Usuario;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "refresh_tokens")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(name = "familia_id", nullable = false)
    private UUID familiaId;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "token_hash", nullable = false, length = 64)
    private String tokenHash;

    @Column(name = "expira_em", nullable = false)
    private Instant expiraEm;

    @Column(name = "usado_em")
    private Instant usadoEm;

    @Column(name = "revogado_em")
    private Instant revogadoEm;

    @Column(length = 45)
    private String ip;

    @Column(name = "user_agent", length = 255)
    private String userAgent;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    RefreshToken(Usuario usuario, UUID familiaId, String tokenHash, Instant expiraEm, String ip, String userAgent) {
        this.usuario = usuario;
        this.familiaId = familiaId;
        this.tokenHash = tokenHash;
        this.expiraEm = expiraEm;
        this.ip = ip;
        this.userAgent = userAgent;
    }

    @PrePersist
    void aoCriar() {
        criadoEm = Instant.now();
    }

    boolean isAtivo(Instant agora) {
        return usadoEm == null && revogadoEm == null && agora.isBefore(expiraEm);
    }

    void marcarComoUsado(Instant agora) {
        usadoEm = agora;
    }
}
