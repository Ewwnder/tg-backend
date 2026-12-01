package com.tg.avisaai.model.Relatorio;

import java.time.LocalDate;

public record PanoramaTemporal(String periodo,
    LocalDate dataInicial,
    LocalDate dataFinal,
    long quantidade) {

}
