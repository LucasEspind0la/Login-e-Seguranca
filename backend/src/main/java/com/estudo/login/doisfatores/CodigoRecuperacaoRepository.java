package com.estudo.login.doisfatores;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CodigoRecuperacaoRepository extends JpaRepository<CodigoRecuperacao, UUID> {

    Optional<CodigoRecuperacao> findFirstByUsuarioIdAndCodigoHashAndUsadoEmIsNull(UUID usuarioId, String codigoHash);

    long countByUsuarioIdAndUsadoEmIsNull(UUID usuarioId);

    @Modifying
    @Query("delete from CodigoRecuperacao c where c.usuarioId = :usuarioId")
    void apagarTodos(@Param("usuarioId") UUID usuarioId);
}
