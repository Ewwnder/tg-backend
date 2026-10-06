package com.tg.avisaai.presentation.dto.ocorrencia;

import java.time.LocalDateTime;

import com.tg.avisaai.model.Ocorrencia.StatusOcorrencia;
import com.tg.avisaai.model.valueobjects.Localizacao;

public record OcorrenciaCompletaResponse(
    String codigoOcorrencia,
    String categoriaNome,
    String descricao,
    LocalDateTime dataOcorrencia,
    String urlFoto,
    Localizacao localizacao,
    Long avaliacoesPositivas,
    Long avaliacoesNegativas,
    StatusOcorrencia statusOcorrencia,
    Boolean usuarioLogadoJaAvaliou,
    String tipoAvaliacao
    

) {

}
