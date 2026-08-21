package com.tg.avisaai.infrastructure.persistence.ocorrencia;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.tg.avisaai.model.Ocorrência.Ocorrencia;

@Repository
public interface OcorrenciaRepositoryMongo extends MongoRepository<Ocorrencia, String> {}