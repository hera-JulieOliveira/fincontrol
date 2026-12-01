package com.fincontrol.usuario;

import java.util.UUID;

public record UsuarioResponse(UUID id, String nome, String email) {

    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNome(), u.getEmail());
    }
}
