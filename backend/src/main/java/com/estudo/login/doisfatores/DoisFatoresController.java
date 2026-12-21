package com.estudo.login.doisfatores;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios/me/2fa")
@RequiredArgsConstructor
public class DoisFatoresController {

    private final DoisFatoresService service;

    public record StatusResponse(boolean ativo) {
    }

    public record SenhaRequest(@NotBlank @Size(max = 128) String senha) {
    }

    public record CodigoRequest(@NotBlank @Pattern(regexp = "\\d{6}") String codigo) {
    }

    public record DesativarRequest(
            @NotBlank @Size(max = 128) String senha,
            @NotBlank @Pattern(regexp = "\\d{6}") String codigo) {
    }

    @GetMapping
    public StatusResponse status(@AuthenticationPrincipal Jwt jwt) {
        return new StatusResponse(service.estaAtivo(id(jwt)));
    }

    @PostMapping("/iniciar")
    public DoisFatoresService.Inicio iniciar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody SenhaRequest req) {
        return service.iniciar(id(jwt), req.senha());
    }

    @PostMapping("/confirmar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirmar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CodigoRequest req) {
        service.confirmar(id(jwt), req.codigo());
    }

    @PostMapping("/desativar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desativar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody DesativarRequest req) {
        service.desativar(id(jwt), req.senha(), req.codigo());
    }

    private static UUID id(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
