package com.estudo.login.doisfatores;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface Desafio2faRepository extends JpaRepository<Desafio2fa, UUID> {

    Optional<Desafio2fa> findByTokenHash(String tokenHash);
}
