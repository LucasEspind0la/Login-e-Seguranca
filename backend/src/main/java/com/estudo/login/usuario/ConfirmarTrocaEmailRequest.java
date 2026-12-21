package com.estudo.login.usuario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ConfirmarTrocaEmailRequest(@NotBlank @Size(max = 100) String token) {}
