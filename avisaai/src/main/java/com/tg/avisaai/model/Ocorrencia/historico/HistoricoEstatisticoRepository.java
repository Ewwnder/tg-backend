package com.tg.avisaai.model.Ocorrencia.historico;

public interface HistoricoEstatisticoRepository {
HistoricoEstatistico buscarPorPeriodo(String periodo);

    boolean consolidar(
        String ocorrenciaId,
        String periodo,
        AgrupamentoHistorico agrupamento
    );
}
