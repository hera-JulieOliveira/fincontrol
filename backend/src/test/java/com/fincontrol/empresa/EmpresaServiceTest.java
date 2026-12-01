package com.fincontrol.empresa;

import com.fincontrol.common.ConflitoException;
import com.fincontrol.common.RegraDeNegocioException;
import com.fincontrol.membro.Membro;
import com.fincontrol.membro.MembroRepository;
import com.fincontrol.membro.Papel;
import com.fincontrol.usuario.Usuario;
import com.fincontrol.usuario.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmpresaServiceTest {

    @Mock EmpresaRepository empresas;
    @Mock MembroRepository membros;
    @Mock UsuarioRepository usuarios;
    @InjectMocks EmpresaService service;

    private final UUID usuarioId = UUID.randomUUID();

    @Test
    void rejeitaCnpjInvalido() {
        assertThatThrownBy(() -> service.criar(usuarioId, new EmpresaRequest("Acme", null, "123")))
                .isInstanceOf(RegraDeNegocioException.class);
        verify(empresas, never()).save(any());
    }

    @Test
    void rejeitaCnpjDuplicado() {
        when(empresas.existsByCnpj("11222333000181")).thenReturn(true);

        assertThatThrownBy(() -> service.criar(usuarioId, new EmpresaRequest("Acme", null, "11.222.333/0001-81")))
                .isInstanceOf(ConflitoException.class);
    }

    @Test
    void criadorViraAdminDaEmpresa() {
        when(empresas.existsByCnpj("11222333000181")).thenReturn(false);
        when(usuarios.getReferenceById(usuarioId)).thenReturn(new Usuario());

        EmpresaResponse resposta = service.criar(usuarioId, new EmpresaRequest("Acme LTDA", "Acme", "11.222.333/0001-81"));

        ArgumentCaptor<Membro> captor = ArgumentCaptor.forClass(Membro.class);
        verify(membros).save(captor.capture());
        assertThat(captor.getValue().getPapel()).isEqualTo(Papel.ADMIN);
        assertThat(resposta.cnpj()).isEqualTo("11222333000181");
        assertThat(resposta.papel()).isEqualTo(Papel.ADMIN);
    }
}
