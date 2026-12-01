package com.fincontrol.auth;

import com.fincontrol.common.ConflitoException;
import com.fincontrol.common.CredenciaisInvalidasException;
import com.fincontrol.usuario.Usuario;
import com.fincontrol.usuario.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UsuarioRepository usuarios;
    @Mock PasswordEncoder encoder;
    @Mock JwtService jwt;
    @InjectMocks AuthService service;

    private Usuario usuarioExistente() {
        Usuario u = new Usuario();
        u.setNome("Ana");
        u.setEmail("ana@teste.com");
        u.setSenhaHash("HASH");
        return u;
    }

    @Test
    void registrarRejeitaEmailDuplicado() {
        when(usuarios.existsByEmailIgnoreCase("ana@teste.com")).thenReturn(true);

        assertThatThrownBy(() -> service.registrar(new RegistroRequest("Ana", "ana@teste.com", "senha12345")))
                .isInstanceOf(ConflitoException.class);
        verify(usuarios, never()).save(any());
    }

    @Test
    void registrarGravaSenhaCriptografadaEEmiteToken() {
        when(usuarios.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(encoder.encode("senha12345")).thenReturn("HASH");
        when(jwt.gerar(any(Usuario.class))).thenReturn("token");

        TokenResponse resposta = service.registrar(new RegistroRequest("Ana", "ana@teste.com", "senha12345"));

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarios).save(captor.capture());
        assertThat(captor.getValue().getSenhaHash()).isEqualTo("HASH");
        assertThat(resposta.accessToken()).isEqualTo("token");
        assertThat(resposta.tokenType()).isEqualTo("Bearer");
    }

    @Test
    void loginRejeitaEmailInexistente() {
        when(usuarios.findByEmailIgnoreCase("x@teste.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.login(new LoginRequest("x@teste.com", "qualquer")))
                .isInstanceOf(CredenciaisInvalidasException.class);
    }

    @Test
    void loginRejeitaSenhaErrada() {
        when(usuarios.findByEmailIgnoreCase("ana@teste.com")).thenReturn(Optional.of(usuarioExistente()));
        when(encoder.matches("errada", "HASH")).thenReturn(false);

        assertThatThrownBy(() -> service.login(new LoginRequest("ana@teste.com", "errada")))
                .isInstanceOf(CredenciaisInvalidasException.class);
    }

    @Test
    void loginValidoRetornaToken() {
        Usuario u = usuarioExistente();
        when(usuarios.findByEmailIgnoreCase("ana@teste.com")).thenReturn(Optional.of(u));
        when(encoder.matches("senha12345", "HASH")).thenReturn(true);
        when(jwt.gerar(u)).thenReturn("token");

        assertThat(service.login(new LoginRequest("ana@teste.com", "senha12345")).accessToken())
                .isEqualTo("token");
    }
}
