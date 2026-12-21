package com.estudo.login.social;

import com.estudo.login.usuario.Usuario;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "usuario_provedores")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UsuarioProvedor {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(nullable = false, length = 20)
    private String provedor;

    @Column(name = "id_no_provedor", nullable = false, length = 255)
    private String idNoProvedor;

    @Column(length = 254)
    private String email;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    public UsuarioProvedor(Usuario usuario, String provedor, String idNoProvedor, String email) {
        this.usuario = usuario;
        this.provedor = provedor;
        this.idNoProvedor = idNoProvedor;
        this.email = email;
    }

    @PrePersist
    void aoCriar() {
        criadoEm = Instant.now();
    }
}
