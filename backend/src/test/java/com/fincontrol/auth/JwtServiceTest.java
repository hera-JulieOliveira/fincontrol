package com.fincontrol.auth;

import com.fincontrol.usuario.Usuario;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.jwt.JwtException;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static SecretKey chave(String segredo) {
        return new SecretKeySpec(segredo.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    private static JwtDecoder decoder(SecretKey key) {
        return NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
    }

    private static Usuario usuario() {
        Usuario u = new Usuario();
        u.setId(UUID.randomUUID());
        u.setNome("Ana");
        return u;
    }

    @Test
    void geraTokenValidoComSubjectDoUsuario() {
        SecretKey key = chave("segredo-apenas-para-testes-com-32-bytes-ou-mais");
        JwtEncoder encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
        JwtService service = new JwtService(encoder, 60);
        Usuario u = usuario();

        Jwt jwt = decoder(key).decode(service.gerar(u));

        assertThat(jwt.getSubject()).isEqualTo(u.getId().toString());
        assertThat(jwt.getClaimAsString("nome")).isEqualTo("Ana");
        assertThat(jwt.getExpiresAt()).isAfter(Instant.now());
    }

    @Test
    void tokenAssinadoComOutraChaveEhRejeitado() {
        SecretKey chaveA = chave("segredo-apenas-para-testes-com-32-bytes-ou-mais");
        SecretKey chaveB = chave("outro-segredo-totalmente-diferente-com-32-bytes");
        JwtService service = new JwtService(new NimbusJwtEncoder(new ImmutableSecret<>(chaveA)), 60);

        String token = service.gerar(usuario());

        assertThatThrownBy(() -> decoder(chaveB).decode(token)).isInstanceOf(JwtException.class);
    }
}
