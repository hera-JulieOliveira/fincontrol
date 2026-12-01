package com.fincontrol.membro;

import java.util.UUID;

public record MembroResponse(UUID usuarioId, String nome, String email, Papel papel) {

    public static MembroResponse de(Membro m) {
        return new MembroResponse(m.getUsuario().getId(), m.getUsuario().getNome(),
                m.getUsuario().getEmail(), m.getPapel());
    }
}
