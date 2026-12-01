package com.tg.avisaai.model.Ocorrencia.historico;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "historico_estatistico")
public class HistoricoEstatistico {

    @Id
    private String periodo;

    private long totalOcorrencias;

    private List<AgrupamentoHistorico> agrupamentos;

    private Instant dataUltimaConsolidacao;

    public HistoricoEstatistico(String periodo) {

        this.periodo = periodo;
        this.totalOcorrencias = 0;
        this.agrupamentos = new ArrayList<>();
    }

    public void adicionarAgrupamento(AgrupamentoHistorico novo) {

        boolean encontrado = false;

        for (int i = 0; i < agrupamentos.size(); i++) {

            AgrupamentoHistorico atual = agrupamentos.get(i);

            if (atual.mesmoAgrupamento(novo)) {

                agrupamentos.set(
                    i,
                    atual.incrementar(novo.quantidade())
                );

                encontrado = true;
                break;
            }
        }

        if (!encontrado) {
            agrupamentos.add(novo);
        }

        totalOcorrencias += novo.quantidade();

        dataUltimaConsolidacao = Instant.now();
    }

    public String getPeriodo() {
        return periodo;
    }

    public long getTotalOcorrencias() {
        return totalOcorrencias;
    }

    public List<AgrupamentoHistorico> getAgrupamentos() {
        return List.copyOf(agrupamentos);
    }

    public Instant getDataUltimaConsolidacao() {
        return dataUltimaConsolidacao;
    }
}