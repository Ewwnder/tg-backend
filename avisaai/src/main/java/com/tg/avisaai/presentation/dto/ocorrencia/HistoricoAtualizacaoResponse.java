package com.tg.avisaai.presentation.dto.ocorrencia;

import java.time.Instant;

import com.tg.avisaai.model.Ocorrencia.StatusOcorrencia;

public record HistoricoAtualizacaoResponse(  StatusOcorrencia status,
    String descricao,
    String urlFoto,
    String responsavelNome,
    Instant dataEnvio) {

}
