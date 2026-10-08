package com.tg.avisaai.application.auth;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import com.tg.avisaai.model.Usuario.Usuario;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwt;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration-time}")
    private long expirationTime;

    private final JwtRefreshService jwtRefreshService;

    public JwtService(@Lazy JwtRefreshService jwtRefreshService){
        this.jwtRefreshService = jwtRefreshService;
    }
    

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String gerarAccessTokenLogin(String userId, String role){
          return Jwts.builder()
            .subject(userId)
            .claim("role", role)
            .issuedAt(new Date(System.currentTimeMillis()))
            .expiration(new Date(System.currentTimeMillis()+expirationTime))
            .signWith(getSigningKey())
            .compact();
    }   
    

    public String renovarAccessToken(String refreshToken) {
       
     Usuario usuario = jwtRefreshService.retornarUserDoToken(refreshToken);
    

       return Jwts.builder()
            .subject(usuario.getId())
            .claim("role", usuario.getRole())
            .issuedAt(new Date(System.currentTimeMillis()))
            .expiration(new Date(System.currentTimeMillis()+expirationTime))
            .signWith(getSigningKey())
            .compact();
    }   

    public Claims extrairClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload(); 
    }

    public String extrairUserId(String token) {
        return extrairClaims(token).getSubject();
    }

    public String extrairRole(String token) {
        return extrairClaims(token).get("role", String.class);
    }

    public boolean tokenValido(String token) {
        try {
            extrairClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

}
