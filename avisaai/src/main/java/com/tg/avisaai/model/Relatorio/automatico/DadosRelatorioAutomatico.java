package com.tg.avisaai.model.Relatorio.automatico;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record DadosRelatorioAutomatico(
        LocalDate dataReferencia,
        Instant dataGeracao,
        LocalDate dataExclusao,
        long novas, long abertas, long criticas, long vencidas,
        long concluidas, long noPrazo, long atrasadas, long semPrazo,
        long arquivadas, long exclusoes,
        List<Linha> linhas) {

    public record Linha(String secao, String grupo, String titulo, String texto) {}
}
