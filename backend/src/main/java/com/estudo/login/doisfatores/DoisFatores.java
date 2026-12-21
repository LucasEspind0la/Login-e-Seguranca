package com.estudo.login.doisfatores;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "dois_fatores")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DoisFatores {

    @Id
    @Column(name = "usuario_id")
    private UUID usuarioId;

    // Segredo TOTP cifrado com AES-GCM (nunca em texto puro no banco)
    @Column(name = "segredo_cifrado", nullable = false)
    private String segredoCifrado;

    @Column(nullable = false)
    private boolean ativo;

    @Column(name = "ativado_em")
    private Instant ativadoEm;

    // Ultimo bloco de 30s aceito: impede usar o mesmo codigo duas vezes
    @Column(name = "ultimo_passo", nullable = false)
    private long ultimoPasso;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    public DoisFatores(UUID usuarioId, String segredoCifrado) {
        this.usuarioId = usuarioId;
        this.segredoCifrado = segredoCifrado;
        this.ativo = false;
        this.ultimoPasso = 0;
        this.criadoEm = Instant.now();
    }

    public void trocarSegredoPendente(String novoSegredoCifrado) {
        this.segredoCifrado = novoSegredoCifrado;
        this.ultimoPasso = 0;
    }

    public void ativar(long passo) {
        this.ativo = true;
        this.ativadoEm = Instant.now();
        this.ultimoPasso = passo;
    }

    public void registrarUso(long passo) {
        this.ultimoPasso = passo;
    }
}
