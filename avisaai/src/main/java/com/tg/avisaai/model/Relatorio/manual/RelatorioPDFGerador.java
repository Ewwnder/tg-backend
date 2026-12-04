package com.tg.avisaai.model.Relatorio.manual;

public interface RelatorioPDFGerador {
    byte[] gerar(ContextoRelatorioManual dados);
}
