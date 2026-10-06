package com.tg.avisaai.model.Ocorrencia;

public interface OcorrenciaAvaliacaoRepository {
    OcorrenciaAvaliacao buscarOcorrenciaAvaliacao(String userId, String ocorrenciaId);
    void salvar(OcorrenciaAvaliacao ocorrenciaAvaliacao);
}
