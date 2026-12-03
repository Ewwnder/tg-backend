package com.tg.avisaai.model.Relatorio.manual;

import com.tg.avisaai.model.Ocorrencia.GrauCriticidade;

public record DadosPorCriticidade(
    GrauCriticidade grauCriticidade,
    long totalOcorrencias,
    long concluidasDentroDoPrazo,
    long concluidasForaDoPrazo,
    long naoConcluidas) {

}
