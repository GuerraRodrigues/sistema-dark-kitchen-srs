package br.com.comandadigital.service;

import br.com.comandadigital.model.Perfil;
import br.com.comandadigital.model.Usuario;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    @Test
    void geraTokenComPerfilEExpiracaoDe8h() {
        JwtService jwt = new JwtService("segredo-de-teste-com-mais-de-32-caracteres-ok", 28800000L);
        Usuario usuario = new Usuario();
        usuario.setNome("Admin");
        usuario.setEmail("admin@email.com");
        usuario.setPerfil(Perfil.ADMIN);
        String token = jwt.gerarToken(usuario);
        Claims claims = jwt.validarEExtrair(token);
        assertEquals("admin@email.com", claims.getSubject());
        assertEquals("ADMIN", claims.get("perfil", String.class));
        assertEquals(28800, jwt.getExpiracaoSegundos());
        long duracaoSegundos = (claims.getExpiration().getTime() - claims.getIssuedAt().getTime()) / 1000;
        assertEquals(28800, duracaoSegundos);
    }

    @Test
    void rejeitaSegredoCurto() {
        assertThrows(IllegalStateException.class, () -> new JwtService("curto", 1000L));
    }
}
