package com.fincontrol.categoria;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/empresas/{empresaId}/categorias")
@RequiredArgsConstructor
public class CategoriaController {

    private final CategoriaService service;

    @GetMapping
    @PreAuthorize("@acesso.leitor(#empresaId)")
    public List<CategoriaResponse> listar(@PathVariable("empresaId") UUID empresaId,
                                          @RequestParam(name = "tipo", required = false) TipoCategoria tipo) {
        return service.listar(empresaId, tipo);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("@acesso.financeiro(#empresaId)")
    public CategoriaResponse criar(@PathVariable("empresaId") UUID empresaId,
                                   @Valid @RequestBody CategoriaRequest req) {
        return service.criar(empresaId, req);
    }
}
