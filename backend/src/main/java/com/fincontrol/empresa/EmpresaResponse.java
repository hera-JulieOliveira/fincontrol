package com.fincontrol.empresa;

import com.fincontrol.membro.Papel;

import java.util.UUID;

public record EmpresaResponse(UUID id, String razaoSocial, String nomeFantasia, String cnpj, Papel papel) {

    public static EmpresaResponse de(Empresa e, Papel papel) {
        return new EmpresaResponse(e.getId(), e.getRazaoSocial(), e.getNomeFantasia(), e.getCnpj(), papel);
    }
}
