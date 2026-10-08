package com.tg.avisaai.model.Ocorrencia;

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
            throw new RuntimeException("Status Ocorrencia inválido");
        }
    }
}
