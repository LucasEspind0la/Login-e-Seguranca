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
@Table(name = "tokens_verificacao")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TokenVerificacao {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoToken tipo;

    @JdbcTypeCode(SqlTypes.CHAR) // a coluna é CHAR(64), não VARCHAR
    @Column(name = "token_hash", nullable = false, length = 64)
    private String tokenHash;

    @Column(name = "expira_em", nullable = false)
    private Instant expiraEm;

    @Column(name = "usado_em")
    private Instant usadoEm;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    public TokenVerificacao(Usuario usuario, TipoToken tipo, String tokenHash, Instant expiraEm) {
        this.usuario = usuario;
        this.tipo = tipo;
        this.tokenHash = tokenHash;
        this.expiraEm = expiraEm;
    }

    @PrePersist
    void aoCriar() {
        criadoEm = Instant.now();
    }

    public boolean isValido(Instant agora) {
        return usadoEm == null && agora.isBefore(expiraEm);
    }

    public void marcarComoUsado(Instant agora) {
        usadoEm = agora;
    }
}
