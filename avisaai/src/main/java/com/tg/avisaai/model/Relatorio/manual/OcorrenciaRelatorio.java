package com.tg.avisaai.model.Relatorio.manual;

import java.time.Instant;

import com.tg.avisaai.model.Ocorrencia.GrauCriticidade;
import com.tg.avisaai.model.Ocorrencia.StatusOcorrencia;

public record OcorrenciaRelatorio(
   String id,
    String descricao,
    String categoriaId,
    String categoriaNome,
    String bairro,
    StatusOcorrencia status,
    GrauCriticidade grauCriticidade,
    Instant dataOcorrencia,
    Instant dataEstimadaSolucao,
    Instant dataConclusao,
    Instant ultimaAtualizacao

) {

}
