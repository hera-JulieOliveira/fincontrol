package com.fincontrol.categoria;

import com.fincontrol.common.ConflitoException;
import com.fincontrol.empresa.EmpresaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categorias;
    private final EmpresaRepository empresas;

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar(UUID empresaId, TipoCategoria tipo) {
        List<Categoria> lista = (tipo == null)
                ? categorias.findByEmpresaIdAndAtivaTrueOrderByNome(empresaId)
                : categorias.findByEmpresaIdAndTipoAndAtivaTrueOrderByNome(empresaId, tipo);
        return lista.stream().map(CategoriaResponse::de).toList();
    }

    @Transactional
    public CategoriaResponse criar(UUID empresaId, CategoriaRequest req) {
        String nome = req.nome().trim();
        if (categorias.existsByEmpresaIdAndNomeIgnoreCaseAndTipo(empresaId, nome, req.tipo())) {
            throw new ConflitoException("Já existe uma categoria com esse nome e tipo");
        }
        Categoria categoria = new Categoria();
        categoria.setEmpresa(empresas.getReferenceById(empresaId));
        categoria.setNome(nome);
        categoria.setTipo(req.tipo());
        categoria.setCor(req.cor());
        categorias.save(categoria);
        return CategoriaResponse.de(categoria);
    }
}
