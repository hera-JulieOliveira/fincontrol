package com.fincontrol.auth;

import com.fincontrol.common.ConflitoException;
import com.fincontrol.common.CredenciaisInvalidasException;
import com.fincontrol.usuario.Usuario;
import com.fincontrol.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    @Transactional
    public TokenResponse registrar(RegistroRequest req) {
        if (usuarios.existsByEmailIgnoreCase(req.email().trim())) {
            throw new ConflitoException("E-mail já cadastrado");
        }
        Usuario usuario = new Usuario();
        usuario.setNome(req.nome().trim());
        usuario.setEmail(req.email());
        usuario.setSenhaHash(encoder.encode(req.senha()));
        usuarios.save(usuario);
        return emitir(usuario);
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest req) {
        // Mesma mensagem para e-mail inexistente e senha errada: não revela qual deles falhou.
        Usuario usuario = usuarios.findByEmailIgnoreCase(req.email().trim())
                .filter(Usuario::isAtivo)
                .filter(u -> encoder.matches(req.senha(), u.getSenhaHash()))
                .orElseThrow(CredenciaisInvalidasException::new);
        return emitir(usuario);
    }

    private TokenResponse emitir(Usuario usuario) {
        return new TokenResponse(jwt.gerar(usuario), "Bearer", jwt.expiracaoEmSegundos());
    }
}
