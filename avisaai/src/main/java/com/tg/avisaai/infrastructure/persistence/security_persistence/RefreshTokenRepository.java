package com.tg.avisaai.infrastructure.persistence.security_persistence;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.tg.avisaai.infrastructure.security.security_entities.RefreshToken;
import java.util.List;


@Repository 
public interface RefreshTokenRepository extends MongoRepository<RefreshToken, String>{
    Optional<RefreshToken> findByToken(String token);
    Optional<RefreshToken> findByUsuarioId(String usuarioId);
}
