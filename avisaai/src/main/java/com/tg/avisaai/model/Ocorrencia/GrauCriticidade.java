package com.tg.avisaai.model.Ocorrencia;

import com.tg.avisaai.application.exceptions.DomainException;

public enum GrauCriticidade {

    BAIXA(30),
    MEDIA(14),
    ALTA(7),
    URGENTE(3);

    private final int prazoDias;

    GrauCriticidade(int prazoDias) {
        this.prazoDias = prazoDias;
    }

    public int getPrazoDias() {
        return prazoDias;
    }

     public static GrauCriticidade doTexto(String texto) {
        if (texto == null) return null;
        try {
            return GrauCriticidade.valueOf(texto.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new DomainException("Status ocorrencia inválido, os válidos são: PENDENTE, EM_ANDAMENTO, ARQUIVADO, CONCLUIDO");
        }
    }
}