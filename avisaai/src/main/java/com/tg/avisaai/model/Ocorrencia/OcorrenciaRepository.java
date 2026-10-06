package com.tg.avisaai.model.Ocorrencia;

import java.util.List;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OcorrenciaRepository {

    void salvar(Ocorrencia ocorrencia);
    List<Ocorrencia> buscarPorLocalizacaoProxima(String latitude, String longitude, double raio);
    Page<Ocorrencia> buscarTodasOcorrencias(Pageable pageable);
    Ocorrencia buscarPorId(String id);
    OcorrenciaAvaliacao buscarOcorrenciaAvaliacao(String userId, String ocorrenciaId);
}
