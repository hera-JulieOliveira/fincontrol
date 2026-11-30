package com.fincontrol.membro;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MembroRepository extends JpaRepository<Membro, UUID> {

    Optional<Membro> findByUsuarioIdAndEmpresaId(UUID usuarioId, UUID empresaId);

    List<Membro> findByUsuarioId(UUID usuarioId);

    List<Membro> findByEmpresaId(UUID empresaId);
}
