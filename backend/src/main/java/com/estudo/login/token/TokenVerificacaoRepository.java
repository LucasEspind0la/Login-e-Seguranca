package com.estudo.login.token;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TokenVerificacaoRepository extends JpaRepository<TokenVerificacao, UUID> {
    Optional<TokenVerificacao> findByTokenHashAndTipo(String tokenHash, TipoToken tipo);
}
