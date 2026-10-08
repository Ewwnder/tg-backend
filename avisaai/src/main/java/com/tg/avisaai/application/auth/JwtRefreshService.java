package com.tg.avisaai.application.auth;

import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.tg.avisaai.infrastructure.persistence.jwt.RefreshTokenRepository;
import com.tg.avisaai.infrastructure.security.RefreshToken;
import com.tg.avisaai.model.Usuario.UsuarioRepository;

@Service 
public class JwtRefreshService {

    @Value ("${jwt.refreshExpirationMs}")
    private Long refreshTokenDurationMs;

    private final RefreshTokenRepository refreshTokenRepository;
    private final UsuarioRepository userRepository;

    
    public JwtRefreshService(RefreshTokenRepository repo, UsuarioRepository userRepo) {
        this.refreshTokenRepository = repo;
        this.userRepository = userRepo;
    }

    public RefreshToken criarRefreshToken(String userId){
        String token = UUID.randomUUID().toString();
        Instant timeEnd = Instant.now().plusMillis(refreshTokenDurationMs);
        RefreshToken refreshToken = new RefreshToken(userId, token, timeEnd);
        
    }
}
