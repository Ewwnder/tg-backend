package com.tg.avisaai.infrastructure.persistence.ocorrencia;

import org.springframework.stereotype.Repository;

import com.tg.avisaai.model.Ocorrencia.OcorrenciaAvaliacao;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaAvaliacaoRepository;

@Repository 
public class OcorrenciaAvalicaoImpl implements OcorrenciaAvaliacaoRepository {

    private final OcorrenciaAvaliacaoRepositoryMongo ocorrenciaAvaliacaoRepositoryMongo;

    public OcorrenciaAvalicaoImpl(OcorrenciaAvaliacaoRepositoryMongo ocorrenciaAvaliacaoRepositoryMongo){

        this.ocorrenciaAvaliacaoRepositoryMongo = ocorrenciaAvaliacaoRepositoryMongo;
    }

    @Override
    public OcorrenciaAvaliacao buscarOcorrenciaAvaliacao(String userId, String ocorrenciaId) {
        return ocorrenciaAvaliacaoRepositoryMongo.findByCodOcorrenciaAndCodUsuario(ocorrenciaId, userId).orElse(null);
    }

    @Override
    public void salvar(OcorrenciaAvaliacao ocorrenciaAvaliacao) {
        ocorrenciaAvaliacaoRepositoryMongo.save(ocorrenciaAvaliacao);
    }

}
