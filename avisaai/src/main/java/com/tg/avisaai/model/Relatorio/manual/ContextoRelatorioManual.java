package com.tg.avisaai.model.Relatorio.manual;

import java.util.List;
import java.util.Map;

import com.tg.avisaai.model.Ocorrencia.StatusOcorrencia;
import com.tg.avisaai.model.Ocorrencia.GrauCriticidade;

public record ContextoRelatorioManual(

    DadosRelatorio dados,

    List<String> bairros,
    List<StatusOcorrencia> status,
    List<GrauCriticidade> grausCriticidade,

    String solicitante,

    Map<String, Long> porStatus,
    Map<String, Long> porBairro,
    Map<String, Long> porCriticidade,

    List<OcorrenciaRelatorio> criticas

) {}