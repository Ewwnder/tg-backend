package com.tg.avisaai.model.Relatorio.automatico;

public interface RelatorioAutomaticoPDFGerador {
    byte[] gerar(DadosRelatorioAutomatico dados);
}
