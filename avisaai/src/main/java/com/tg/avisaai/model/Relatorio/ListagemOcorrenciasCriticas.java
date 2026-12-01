package com.tg.avisaai.model.Relatorio;

import java.util.List;

public record ListagemOcorrenciasCriticas(
    List<OcorrenciaRelatorio> urgentes,
    List<OcorrenciaRelatorio> altas,
    List<OcorrenciaRelatorio> medias,
    List<OcorrenciaRelatorio> baixas
) {

}
