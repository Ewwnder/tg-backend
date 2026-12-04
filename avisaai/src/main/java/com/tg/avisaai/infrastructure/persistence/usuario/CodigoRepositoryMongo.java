 package com.tg.avisaai.infrastructure.persistence.usuario;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.tg.avisaai.model.Usuario.CodigoVerificacao;

@Repository
public interface CodigoRepositoryMongo extends MongoRepository<CodigoVerificacao, String>{

    Optional<CodigoVerificacao> findFirstByEmailOrderByDataCriacaoDesc(String email);

    Optional<CodigoVerificacao> findByEmail(String email);
    void deleteAllByEmail(String email);
}
