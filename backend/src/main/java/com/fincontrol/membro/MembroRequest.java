package com.fincontrol.membro;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MembroRequest(
        @NotBlank @Email String email,
        @NotNull Papel papel
) {
}
