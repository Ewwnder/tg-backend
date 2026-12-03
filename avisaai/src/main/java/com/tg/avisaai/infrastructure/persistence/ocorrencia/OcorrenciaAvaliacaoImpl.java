package com.tg.avisaai.infrastructure.persistence.ocorrencia;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.tg.avisaai.model.Ocorrencia.avaliacao.OcorrenciaAvaliacao;
import com.tg.avisaai.model.Ocorrencia.avaliacao.OcorrenciaAvaliacaoRepository;

@Repository 
public class OcorrenciaAvaliacaoImpl implements OcorrenciaAvaliacaoRepository {

    private final OcorrenciaAvaliacaoRepositoryMongo ocorrenciaAvaliacaoRepositoryMongo;

    public OcorrenciaAvaliacaoImpl(OcorrenciaAvaliacaoRepositoryMongo ocorrenciaAvaliacaoRepositoryMongo){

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

    @Override
    public List<String> buscarUsuariosQueAvaliaram(String ocorrenciaId) {
        List<OcorrenciaAvaliacao> lista = ocorrenciaAvaliacaoRepositoryMongo.findByCodOcorrencia(ocorrenciaId);
        return lista.stream()
            .map(oa -> oa.getCodUsuario())
            .toList();
    }

}
