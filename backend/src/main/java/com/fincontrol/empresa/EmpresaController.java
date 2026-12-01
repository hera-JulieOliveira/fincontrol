package com.fincontrol.empresa;

import jakarta.validation.Valid;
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

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/empresas")
@RequiredArgsConstructor
public class EmpresaController {

    private final EmpresaService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmpresaResponse criar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody EmpresaRequest req) {
        return service.criar(UUID.fromString(jwt.getSubject()), req);
    }

    @GetMapping
    public List<EmpresaResponse> listar(@AuthenticationPrincipal Jwt jwt) {
        return service.listar(UUID.fromString(jwt.getSubject()));
    }
}
