package com.tg.avisaai.application.relatorio;

import org.springframework.stereotype.Service;

import com.tg.avisaai.model.Relatorio.DadosRelatorio;
import com.tg.avisaai.model.Relatorio.RelatorioPDFGerador;

@Service 
public class MontarRelatorioPDFUseCase {

    private final RelatorioPDFGerador relatorioPdfGenerator;

    public MontarRelatorioPDFUseCase(RelatorioPDFGerador relatorioPdfGenerator) {

        this.relatorioPdfGenerator = relatorioPdfGenerator;
    }

    public byte[] executar(DadosRelatorio dados){
        if (dados == null) {
            throw new IllegalArgumentException(
                    "Os dados do relatório são obrigatórios."
            );
        }

        return relatorioPdfGenerator.gerar(dados);
    }
}
