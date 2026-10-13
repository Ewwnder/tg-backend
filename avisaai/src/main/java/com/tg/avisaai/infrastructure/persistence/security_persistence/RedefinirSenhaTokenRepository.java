package com.tg.avisaai.infrastructure.persistence.security_persistence;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.tg.avisaai.infrastructure.security.security_entities.RedefinirSenhaToken;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RedefinirSenhaTokenRepository extends MongoRepository<RedefinirSenhaToken, String>{

    Optional<RedefinirSenhaToken> findByUsuarioId(String userId);
    Optional<RedefinirSenhaToken> findByToken(String token);
}
