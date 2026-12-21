package com.estudo.login.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EsqueciSenhaRequest(@NotBlank @Email @Size(max = 254) String email) {}
