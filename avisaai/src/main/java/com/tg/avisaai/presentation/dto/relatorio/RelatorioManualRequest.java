package com.tg.avisaai.presentation.dto.relatorio;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.NotNull;

public record RelatorioManualRequest(
    @NotNull
    LocalDate dataInicial,

    @NotNull
    LocalDate dataFinal,

    List<String> bairros,

    List<String> status,

    List<String> grausCriticidade) {

}
