package com.tg.avisaai.model.Ocorrencia;

import java.util.List;

public interface OcorrenciaRepository {

    void salvar(Ocorrencia ocorrencia);
    List<Ocorrencia> buscarPorLocalizacaoProxima(String latitude, String longitude, double raio);
    List<Ocorrencia> buscarTodasOcorrencias();
}
