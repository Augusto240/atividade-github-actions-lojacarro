package br.org.edu.ifrn.lojacarro.security;

import br.org.edu.ifrn.lojacarro.model.Usuario;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Component
public class JwtTokenProvider {

    private final SecretKey chave;
    private final long validadeMinutos;

    public JwtTokenProvider(@Value("${jwt.segredo}") String segredo,
                            @Value("${jwt.validade-minutos:480}") long validadeMinutos) {
        if (segredo == null || segredo.isBlank()) {
            throw new IllegalStateException("Defina a variavel de ambiente JWT_SECRET");
        }
        this.chave = Keys.hmacShaKeyFor(sha256(segredo));
        this.validadeMinutos = validadeMinutos;
    }

    public String gerarToken(Usuario usuario) {
        Instant agora = Instant.now();
        return Jwts.builder()
                .subject(usuario.getEmail())
                .claim("id", usuario.getId())
                .claim("nome", usuario.getNome())
                .claim("perfil", usuario.getPerfil().name())
                .issuedAt(Date.from(agora))
                .expiration(Date.from(agora.plus(validadeMinutos, ChronoUnit.MINUTES)))
                .signWith(chave)
                .compact();
    }

    public Long lerUsuarioId(String token) {
        return Jwts.parser()
                .verifyWith(chave)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .get("id", Long.class);
    }

    private byte[] sha256(String texto) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(texto.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
