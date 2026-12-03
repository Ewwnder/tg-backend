package com.tg.avisaai.model.Relatorio.manual;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record DadosRelatorio(Instant dataGeracao,
    LocalDate dataInicial,
    LocalDate dataFinal,
    ResumoRelatorio resumo,
    List<PanoramaTemporal> panoramaTemporal,
    List<DadosPorBairro> dadosPorBairro,
    List<DadosPorCriticidade> dadosPorCriticidade,
    ListagemOcorrenciasCriticas ocorrenciasCriticas) {

}
