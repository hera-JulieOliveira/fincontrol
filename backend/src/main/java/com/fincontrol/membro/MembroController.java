package com.fincontrol.membro;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/empresas/{empresaId}/membros")
@RequiredArgsConstructor
public class MembroController {

    private final MembroService service;

    @GetMapping
    @PreAuthorize("@acesso.admin(#empresaId)")
    public List<MembroResponse> listar(@PathVariable("empresaId") UUID empresaId) {
        return service.listar(empresaId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("@acesso.admin(#empresaId)")
    public MembroResponse adicionar(@PathVariable("empresaId") UUID empresaId,
                                    @Valid @RequestBody MembroRequest req) {
        return service.adicionar(empresaId, req);
    }
}
