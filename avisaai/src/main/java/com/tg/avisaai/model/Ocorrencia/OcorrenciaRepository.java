package com.tg.avisaai.model.Ocorrencia;

import java.util.List;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OcorrenciaRepository {

    void salvar(Ocorrencia ocorrencia);
    List<Ocorrencia> buscarPorLocalizacaoProxima(String latitude, String longitude, double raio);
    Page<Ocorrencia> buscarTodasOcorrencias(String status, String categoria, Boolean feitosPorMim, Pageable pageable);
    Ocorrencia buscarPorId(String id);
    List<Ocorrencia> buscarPorLocalizacaoProximaSugestao(Double latitude, Double longitude, String categoriaId, double raioMetros);
}
    