package com.tg.avisaai.model.Ocorrencia;

import com.tg.avisaai.application.exceptions.DomainException;

public enum StatusOcorrencia {
    PENDENTE,
    EM_ANDAMENTO,
    ARQUIVADO,
    CONCLUIDO;

    public static StatusOcorrencia doTexto(String texto) {
        if (texto == null) return null;
        try {
            return StatusOcorrencia.valueOf(texto.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new DomainException("Status ocorrencia inválido, os válidos são: PENDENTE, EM_ANDAMENTO, ARQUIVADO, CONCLUIDO");
        }
    }
}
