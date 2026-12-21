package com.estudo.login.usuario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AlterarSenhaRequest(
        @NotBlank @Size(max = 128) String senhaAtual,
        @NotBlank @Size(min = 12, max = 128) String novaSenha
) {}
