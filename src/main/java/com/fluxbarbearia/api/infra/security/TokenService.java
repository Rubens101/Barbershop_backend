package com.fluxbarbearia.api.infra.security;

import com.fluxbarbearia.api.models.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;

@Service
public class TokenService {

    // Essa chave deve estar no seu application.properties
    @Value("${api.security.token.secret}")
    private String secret;

    public String gerarToken(User usuario) {
        Key key = Keys.hmacShaKeyFor(secret.getBytes());
        
        // O token expira em 2 horas
        long expiracao = 7200000; 
        Date agora = new Date();
        Date dataExpiracao = new Date(agora.getTime() + expiracao);

        return Jwts.builder()
                .setIssuer("Flux Barbearia API")
                .setSubject(usuario.getEmail())
                .setIssuedAt(agora)
                .setExpiration(dataExpiracao)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public String validarToken(String token) {
        try {
            Key key = Keys.hmacShaKeyFor(secret.getBytes());
            return Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject();
        } catch (Exception e) {
            return null; // Token inválido ou expirado
        }
    }
}