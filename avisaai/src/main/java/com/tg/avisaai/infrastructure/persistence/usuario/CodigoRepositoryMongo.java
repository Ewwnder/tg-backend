 package com.tg.avisaai.infrastructure.persistence.usuario;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Component;

import com.tg.avisaai.model.Usuario.CodigoVerificacao;

@Component
public interface CodigoRepositoryMongo extends MongoRepository<CodigoVerificacao, String>{

}
