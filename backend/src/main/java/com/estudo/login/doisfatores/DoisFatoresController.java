package com.estudo.login.doisfatores;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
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

    public record SenhaRequest(@NotBlank @Size(max = 128) String senha) {
    }

    public record CodigoRequest(@NotBlank @Pattern(regexp = "\\d{6}") String codigo) {
    }

    public record SenhaECodigoRequest(
            @NotBlank @Size(max = 128) String senha,
            @NotBlank @Pattern(regexp = "\\d{6}") String codigo) {
    }

    public record CodigosResponse(List<String> codigos) {
    }

    @GetMapping
    public DoisFatoresService.Status status(@AuthenticationPrincipal Jwt jwt) {
        return service.status(id(jwt));
    }

    @PostMapping("/iniciar")
    public DoisFatoresService.Inicio iniciar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody SenhaRequest req) {
        return service.iniciar(id(jwt), req.senha());
    }

    @PostMapping("/confirmar")
    public CodigosResponse confirmar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CodigoRequest req) {
        return new CodigosResponse(service.confirmar(id(jwt), req.codigo()));
    }

    @PostMapping("/codigos-recuperacao")
    public CodigosResponse regenerarCodigos(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody SenhaECodigoRequest req) {
        return new CodigosResponse(service.regenerarCodigos(id(jwt), req.senha(), req.codigo()));
    }

    @PostMapping("/desativar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desativar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody SenhaECodigoRequest req) {
        service.desativar(id(jwt), req.senha(), req.codigo());
    }

    private static UUID id(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
