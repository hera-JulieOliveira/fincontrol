package com.fincontrol.empresa;

import com.fincontrol.common.Cnpj;
import com.fincontrol.common.ConflitoException;
import com.fincontrol.common.RegraDeNegocioException;
import com.fincontrol.membro.Membro;
import com.fincontrol.membro.MembroRepository;
import com.fincontrol.membro.Papel;
import com.fincontrol.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmpresaService {

    private final EmpresaRepository empresas;
    private final MembroRepository membros;
    private final UsuarioRepository usuarios;

    /** Cria a empresa e já registra quem criou como ADMIN, na mesma transação. */
    @Transactional
    public EmpresaResponse criar(UUID usuarioId, EmpresaRequest req) {
        String cnpj = Cnpj.normalizar(req.cnpj());
        if (!Cnpj.valido(cnpj)) {
            throw new RegraDeNegocioException("CNPJ inválido");
        }
        if (empresas.existsByCnpj(cnpj)) {
            throw new ConflitoException("CNPJ já cadastrado");
        }

        Empresa empresa = new Empresa();
        empresa.setRazaoSocial(req.razaoSocial().trim());
        empresa.setNomeFantasia(req.nomeFantasia() == null ? null : req.nomeFantasia().trim());
        empresa.setCnpj(cnpj);
        empresas.save(empresa);

        Membro membro = new Membro();
        membro.setUsuario(usuarios.getReferenceById(usuarioId));
        membro.setEmpresa(empresa);
        membro.setPapel(Papel.ADMIN);
        membros.save(membro);

        return EmpresaResponse.de(empresa, Papel.ADMIN);
    }

    @Transactional(readOnly = true)
    public List<EmpresaResponse> listar(UUID usuarioId) {
        return membros.listarDoUsuario(usuarioId).stream()
                .map(m -> EmpresaResponse.de(m.getEmpresa(), m.getPapel()))
                .toList();
    }
}
