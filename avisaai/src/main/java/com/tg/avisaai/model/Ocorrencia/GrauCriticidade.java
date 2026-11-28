package com.tg.avisaai.model.Ocorrencia;

public enum GrauCriticidade {

    BAIXA(30),
    MEDIA(15),
    ALTA(7),
    URGENTE(3);

    private final int prazoDias;

    GrauCriticidade(int prazoDias) {
        this.prazoDias = prazoDias;
    }

    public int getPrazoDias() {
        return prazoDias;
    }
}