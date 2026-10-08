package com.tg.avisaai.application.auth;

import com.tg.avisaai.presentation.controllers.UsuarioController;
import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.tg.avisaai.infrastructure.persistence.jwt.RefreshTokenRepository;
import com.tg.avisaai.infrastructure.security.RefreshToken;
import com.tg.avisaai.model.Usuario.Usuario;
import com.tg.avisaai.model.Usuario.UsuarioRepository;

@Service 
public class JwtRefreshService {

    private final UsuarioController usuarioController;

    @Value ("${jwt.refreshExpirationMs}")
    private Long refreshTokenDurationMs;

    private final RefreshTokenRepository refreshTokenRepository;
    private final UsuarioRepository userRepository;

    
    public JwtRefreshService(RefreshTokenRepository repo, UsuarioRepository userRepo, UsuarioController usuarioController) {
        this.refreshTokenRepository = repo;
        this.userRepository = userRepo;
        this.usuarioController = usuarioController;
    }

    public RefreshToken criarRefreshToken(String userId){
        String token = UUID.randomUUID().toString();
        Instant timeEnd = Instant.now().plusMillis(refreshTokenDurationMs);
        RefreshToken refreshToken = new RefreshToken(userId, token, timeEnd);

        return refreshTokenRepository.save(refreshToken);
    }

    public Usuario retornarUserDoToken(String refreshToken){
        RefreshToken refresh = refreshTokenRepository.findByToken(refreshToken).orElseThrow(()-> new RuntimeException("Refresh token não encontrado!"));
        return userRepository.buscarPeloId(refresh.getUsuarioId());
    }   

    public boolean verificarExpiracao(String refreshToken) {
        RefreshToken refresh = refreshTokenRepository.findByToken(refreshToken).orElseThrow(()-> new RuntimeException("Refresh token não encontrado!"));

        if(refresh.getDataExpiracao().isBefore(Instant.now())){
            refreshTokenRepository.delete(refresh);
            return true;
        }
        return false;
        
    
    }
}
