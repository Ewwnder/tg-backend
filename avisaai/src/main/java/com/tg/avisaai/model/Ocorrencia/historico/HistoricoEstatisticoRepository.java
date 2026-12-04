package com.tg.avisaai.model.Ocorrencia.historico;

import java.time.Instant;
import java.util.List;

import com.tg.avisaai.model.Ocorrencia.Ocorrencia;

public interface HistoricoEstatisticoRepository {
    List<Ocorrencia> buscarFinalizadasAntesDe(
        Instant limite
    );

    boolean consolidarHistorico(
        String ocorrenciaId,
        Instant limite,
        String periodo,
        AgrupamentoHistorico agrupamento
    );

    boolean excluirOcorrencia(
        String ocorrenciaId,
        Instant limite
    );
}
