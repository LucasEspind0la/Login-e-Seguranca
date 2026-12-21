package com.estudo.login.social;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UsuarioProvedorRepository extends JpaRepository<UsuarioProvedor, UUID> {
    Optional<UsuarioProvedor> findByProvedorAndIdNoProvedor(String provedor, String idNoProvedor);
}
