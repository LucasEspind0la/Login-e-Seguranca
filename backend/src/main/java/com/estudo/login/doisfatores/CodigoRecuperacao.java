package com.estudo.login.doisfatores;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "codigos_recuperacao")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CodigoRecuperacao {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "usuario_id", nullable = false)
    private UUID usuarioId;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "codigo_hash", length = 64, nullable = false)
    private String codigoHash;

    @Column(name = "usado_em")
    private Instant usadoEm;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    public CodigoRecuperacao(UUID usuarioId, String codigoHash) {
        this.usuarioId = usuarioId;
        this.codigoHash = codigoHash;
        this.criadoEm = Instant.now();
    }

    public void usar(Instant agora) {
        this.usadoEm = agora;
    }
}
