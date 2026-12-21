package com.estudo.login.usuario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AlterarNomeRequest(@NotBlank @Size(max = 120) String nome) {}
