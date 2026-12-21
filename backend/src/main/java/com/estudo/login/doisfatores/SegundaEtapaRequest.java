package com.estudo.login.doisfatores;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** codigo: 6 digitos do app OU um codigo de recuperacao (ABCD-EFGH). */
public record SegundaEtapaRequest(
        @NotBlank @Size(max = 100) String desafio,
        @NotBlank @Size(max = 20) String codigo) {
}
