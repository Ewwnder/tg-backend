package com.tg.avisaai.model.Relatorio.manual;

import java.time.LocalDate;
import java.util.Map;

import com.tg.avisaai.model.Ocorrencia.StatusOcorrencia;

public record DadosPorBairro(
    String bairro,
    long totalOcorrencias,
    Map<StatusOcorrencia, Long> quantidadePorStatus,
    LocalDate diaComMaisOcorrencias,
    LocalDate diaComMenosOcorrencias,
    ListagemOcorrenciasCriticas ocorrenciasCriticas) {

}
