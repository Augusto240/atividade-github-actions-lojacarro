package br.org.edu.ifrn.lojacarro.security;

import br.org.edu.ifrn.lojacarro.model.Perfil;
import br.org.edu.ifrn.lojacarro.model.Usuario;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {

    private final JwtTokenProvider tokenProvider = new JwtTokenProvider("segredo-de-teste", 60);

    @Test
    void tokenGeradoGuardaOIdDoUsuario() {
        String token = tokenProvider.gerarToken(usuario());

        assertEquals(7L, tokenProvider.lerUsuarioId(token));
    }

    @Test
    void tokenAssinadoComOutroSegredoERecusado() {
        String token = new JwtTokenProvider("outro-segredo", 60).gerarToken(usuario());

        assertThrows(JwtException.class, () -> tokenProvider.lerUsuarioId(token));
    }

    @Test
    void tokenVencidoERecusado() {
        String token = new JwtTokenProvider("segredo-de-teste", -1).gerarToken(usuario());

        assertThrows(JwtException.class, () -> tokenProvider.lerUsuarioId(token));
    }

    @Test
    void naoSobeSemSegredo() {
        assertThrows(IllegalStateException.class, () -> new JwtTokenProvider(" ", 60));
    }

    private Usuario usuario() {
        Usuario usuario = new Usuario();
        usuario.setId(7L);
        usuario.setNome("Maria");
        usuario.setEmail("maria@email.com");
        usuario.setPerfil(Perfil.CLIENTE);
        return usuario;
    }
}
