package com.fincontrol.config;

import com.fincontrol.membro.MembroRepository;
import com.fincontrol.membro.Papel;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Regras de permissão por empresa, usadas em @PreAuthorize("@acesso.admin(#empresaId)").
 * O papel é consultado no banco porque varia de empresa para empresa.
 */
@Component("acesso")
@RequiredArgsConstructor
public class Acesso {

    private final MembroRepository membros;

    public boolean leitor(UUID empresaId) {
        return tem(empresaId, Papel.LEITOR);
    }

    public boolean financeiro(UUID empresaId) {
        return tem(empresaId, Papel.FINANCEIRO);
    }

    public boolean admin(UUID empresaId) {
        return tem(empresaId, Papel.ADMIN);
    }

    private boolean tem(UUID empresaId, Papel minimo) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return false;
        }
        UUID usuarioId;
        try {
            usuarioId = UUID.fromString(auth.getName());
        } catch (IllegalArgumentException e) {
            return false;
        }
        return membros.findByUsuarioIdAndEmpresaId(usuarioId, empresaId)
                .map(m -> m.getPapel().temAoMenos(minimo))
                .orElse(false);
    }
}
