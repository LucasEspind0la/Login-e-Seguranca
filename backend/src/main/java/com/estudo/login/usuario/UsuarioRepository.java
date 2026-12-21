package com.estudo.login.usuario;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {
    boolean existsByEmailIgnoreCase(String email); // aproveita o índice LOWER(email)
}
