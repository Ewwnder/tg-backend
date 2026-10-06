package com.tg.avisaai.infrastructure.persistence.ocorrencia;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.tg.avisaai.model.Ocorrencia.OcorrenciaAvaliacao;

public interface OcorrenciaAvaliacaoRepositoryMongo  extends  MongoRepository<OcorrenciaAvaliacao, String>{
    Optional<OcorrenciaAvaliacao> findByCodOcorrenciaAndCodUsuario(String codOcorrencia, String codUsuario);
}
