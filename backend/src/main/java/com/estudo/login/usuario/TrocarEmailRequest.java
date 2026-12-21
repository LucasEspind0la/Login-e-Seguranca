package com.estudo.login.usuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TrocarEmailRequest(
        @NotBlank @Email @Size(max = 254) String novoEmail,
        @NotBlank @Size(max = 128) String senhaAtual
) {}
