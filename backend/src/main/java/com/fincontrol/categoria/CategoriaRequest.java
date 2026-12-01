package com.fincontrol.categoria;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(
        @NotBlank @Size(max = 80) String nome,
        @NotNull TipoCategoria tipo,
        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "a cor deve estar no formato #RRGGBB") String cor
) {
}
