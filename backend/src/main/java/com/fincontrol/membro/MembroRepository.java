package com.fincontrol.membro;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MembroRepository extends JpaRepository<Membro, UUID> {

    Optional<Membro> findByUsuarioIdAndEmpresaId(UUID usuarioId, UUID empresaId);

    boolean existsByUsuarioIdAndEmpresaId(UUID usuarioId, UUID empresaId);

    @Query("select m from Membro m join fetch m.empresa e "
            + "where m.usuario.id = :usuarioId order by e.razaoSocial")
    List<Membro> listarDoUsuario(@Param("usuarioId") UUID usuarioId);

    @Query("select m from Membro m join fetch m.usuario u "
            + "where m.empresa.id = :empresaId order by u.nome")
    List<Membro> listarDaEmpresa(@Param("empresaId") UUID empresaId);
}
