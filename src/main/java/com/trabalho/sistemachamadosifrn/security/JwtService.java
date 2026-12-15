
package com.trabalho.sistemachamadosifrn.security;

import com.trabalho.sistemachamadosifrn.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey secretKey;
    private final long expirationMs;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-ms}") long expirationMs
    ) {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
        this.expirationMs = expirationMs;
    }

    // Gera um token JWT com e-mail, perfil e datas de emissão/expiração.
    public String generateToken(UserDetails userDetails) {

        Date agora = new Date();
        Date expiracao = new Date(agora.getTime() + expirationMs);

        if (!(userDetails instanceof Usuario usuario)) {
            throw new IllegalArgumentException(
                    "O usuário informado não possui o perfil necessário para gerar o token"
            );
        }

        return Jwts.builder()
                .subject(userDetails.getUsername())
                .claim("perfil", usuario.getTipo().name())
                .issuedAt(agora)
                .expiration(expiracao)
                .signWith(secretKey)
                .compact();
    }

    // Extrai o e-mail do token.
    public String extractUsername(String token) {
        return extractClaims(token).getSubject();
    }

    // Extrai o perfil do usuário do token.
    public String extractPerfil(String token) {
        return extractClaims(token).get("perfil", String.class);
    }

    // Verifica se o token pertence ao usuário e não está expirado.
    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            Claims claims = extractClaims(token);

            String username = claims.getSubject();
            Date expiracao = claims.getExpiration();

            return username.equals(userDetails.getUsername())
                    && expiracao != null
                    && expiracao.after(new Date());

        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // Lê e valida as informações do token usando a chave secreta.
    private Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
