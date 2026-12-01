package com.fincontrol.membro;

import com.fincontrol.common.ConflitoException;
import com.fincontrol.common.RecursoNaoEncontradoException;
import com.fincontrol.empresa.EmpresaRepository;
import com.fincontrol.usuario.Usuario;
import com.fincontrol.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MembroService {

    private final MembroRepository membros;
    private final UsuarioRepository usuarios;
    private final EmpresaRepository empresas;

    @Transactional(readOnly = true)
    public List<MembroResponse> listar(UUID empresaId) {
        return membros.listarDaEmpresa(empresaId).stream().map(MembroResponse::de).toList();
    }

    @Transactional
    public MembroResponse adicionar(UUID empresaId, MembroRequest req) {
        Usuario usuario = usuarios.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Nenhum usuário com esse e-mail. A pessoa precisa se cadastrar primeiro."));
        if (membros.existsByUsuarioIdAndEmpresaId(usuario.getId(), empresaId)) {
            throw new ConflitoException("Usuário já é membro desta empresa");
        }
        Membro membro = new Membro();
        membro.setUsuario(usuario);
        membro.setEmpresa(empresas.getReferenceById(empresaId));
        membro.setPapel(req.papel());
        membros.save(membro);
        return MembroResponse.de(membro);
    }
}
