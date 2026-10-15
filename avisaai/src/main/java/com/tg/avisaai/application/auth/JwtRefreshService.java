package com.tg.avisaai.application.auth;

import com.tg.avisaai.presentation.controllers.UsuarioController;
import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.tg.avisaai.application.exceptions.NotFoundException;
import com.tg.avisaai.infrastructure.persistence.security_persistence.RefreshTokenRepository;
import com.tg.avisaai.infrastructure.security.security_entities.RefreshToken;
import com.tg.avisaai.model.Usuario.Usuario;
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
        
        RefreshToken refreshToken = refreshTokenRepository.findByUsuarioId(userId).orElse(null);
        if(refreshToken!=null){
            refreshTokenRepository.delete(refreshToken);
        }
        String token = UUID.randomUUID().toString();
        Instant timeEnd = Instant.now().plusMillis(refreshTokenDurationMs);
        
        refreshToken = new RefreshToken(userId, token, timeEnd);

        return refreshTokenRepository.save(refreshToken);
    }

    public Usuario retornarUserDoToken(String refreshToken){
        RefreshToken refresh = refreshTokenRepository.findByToken(refreshToken).orElseThrow(()-> new NotFoundException("Refresh token não encontrado!"));
        return userRepository.buscarPeloId(refresh.getUsuarioId());
    }   

    public boolean verificarExpiracao(String refreshToken) {
        RefreshToken refresh = refreshTokenRepository.findByToken(refreshToken).orElseThrow(()-> new NotFoundException("Refresh token não encontrado!"));

        if(refresh.getDataExpiracao().isBefore(Instant.now())){
            refreshTokenRepository.delete(refresh);
            return true;
        }
        return false;
        
    
    }
}
