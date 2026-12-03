package com.tg.avisaai.model.Ocorrencia.avaliacao;

import java.util.List;

public interface OcorrenciaAvaliacaoRepository {
    OcorrenciaAvaliacao buscarOcorrenciaAvaliacao(String userId, String ocorrenciaId);
    void salvar(OcorrenciaAvaliacao ocorrenciaAvaliacao);
    List<String> buscarUsuariosQueAvaliaram(String ocorrenciaId);
}
