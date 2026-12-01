package com.tg.avisaai.presentation.dto.relatorio;

import java.time.LocalDate;
import java.util.List;

import com.tg.avisaai.model.Ocorrencia.GrauCriticidade;
import com.tg.avisaai.model.Ocorrencia.StatusOcorrencia;

import jakarta.validation.constraints.NotNull;

public record RelatorioManualRequest(
    @NotNull
    LocalDate dataInicial,

    @NotNull
    LocalDate dataFinal,

    List<String> bairros,

    List<StatusOcorrencia> status,

    List<GrauCriticidade> grausCriticidade) {

}
