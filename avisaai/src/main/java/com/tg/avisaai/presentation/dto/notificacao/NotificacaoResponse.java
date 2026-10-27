package com.tg.avisaai.presentation.dto.notificacao;

import java.time.Instant;

public record NotificacaoResponse(
    String ocorrenciaId,
    String usuarioId,
    String tipoAlteracao,
    String mensagem,
    boolean lida,
    Instant dataNotificacao
) {

}
