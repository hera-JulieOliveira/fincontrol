package com.fincontrol.categoria;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CategoriaRepository extends JpaRepository<Categoria, UUID> {

    List<Categoria> findByEmpresaIdAndAtivaTrueOrderByNome(UUID empresaId);

    List<Categoria> findByEmpresaIdAndTipoAndAtivaTrueOrderByNome(UUID empresaId, TipoCategoria tipo);

    boolean existsByEmpresaIdAndNomeIgnoreCaseAndTipo(UUID empresaId, String nome, TipoCategoria tipo);
}
