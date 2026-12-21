package com.estudo.login.token;

import com.estudo.login.usuario.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface TokenVerificacaoRepository extends JpaRepository<TokenVerificacao, UUID> {

    Optional<TokenVerificacao> findByTokenHashAndTipo(String tokenHash, TipoToken tipo);

    @Modifying
    @Query("update TokenVerificacao t set t.usadoEm = :agora "
            + "where t.usuario = :usuario and t.tipo = :tipo and t.usadoEm is null")
    int invalidarAnteriores(@Param("usuario") Usuario usuario,
                            @Param("tipo") TipoToken tipo,
                            @Param("agora") Instant agora);
}
