package com.tg.avisaai.model.Ocorrencia.historico;

import java.util.Objects;

public record AgrupamentoHistorico(
    String categoriaId,
    String bairro,
    String status,
    String criticidade,
    long quantidade) {

    public boolean mesmoAgrupamento(AgrupamentoHistorico outro) {
        return Objects.equals(categoriaId, outro.categoriaId())
            && Objects.equals(bairro, outro.bairro())
            && Objects.equals(status, outro.status())
            && Objects.equals(criticidade, outro.criticidade());
    }

    public AgrupamentoHistorico incrementar(long valor) {

        return new AgrupamentoHistorico(
            categoriaId,
            bairro,
            status,
            criticidade,
            quantidade + valor
        );
    }

}
