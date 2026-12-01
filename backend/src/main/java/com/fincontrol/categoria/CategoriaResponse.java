package com.fincontrol.categoria;

import java.util.UUID;

public record CategoriaResponse(UUID id, String nome, TipoCategoria tipo, String cor) {

    public static CategoriaResponse de(Categoria c) {
        return new CategoriaResponse(c.getId(), c.getNome(), c.getTipo(), c.getCor());
    }
}
