package com.tg.avisaai.infrastructure.persistence.jwt;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.tg.avisaai.infrastructure.security.RefreshToken;

@Repository 
public interface RefreshTokenRepository extends MongoRepository<RefreshToken, String>{
    Optional<RefreshToken> findByToken(String token);

}
