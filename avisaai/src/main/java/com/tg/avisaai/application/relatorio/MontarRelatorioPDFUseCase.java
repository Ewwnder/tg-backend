package com.tg.avisaai.application.relatorio;

import org.springframework.stereotype.Service;

import com.tg.avisaai.application.exceptions.RequisicaoInvalidaException;
import com.tg.avisaai.model.Relatorio.automatico.DadosRelatorioAutomatico;
import com.tg.avisaai.model.Relatorio.automatico.RelatorioAutomaticoPDFGerador;
import com.tg.avisaai.model.Relatorio.manual.DadosRelatorio;
import com.tg.avisaai.model.Relatorio.manual.RelatorioPDFGerador;
import com.tg.avisaai.application.exceptions.RequisicaoInvalidaException;
import com.tg.avisaai.model.Relatorio.manual.ContextoRelatorioManual;
@Service 
public class MontarRelatorioPDFUseCase {

    private final RelatorioPDFGerador relatorioPdfGenerator;
    private final RelatorioAutomaticoPDFGerador relatorioAutomaticoPDFGerador;

    public MontarRelatorioPDFUseCase(RelatorioPDFGerador relatorioPdfGenerator, RelatorioAutomaticoPDFGerador relatorioAutomaticoPDFGerador) {
        this.relatorioAutomaticoPDFGerador = relatorioAutomaticoPDFGerador;
        this.relatorioPdfGenerator = relatorioPdfGenerator;
    }

    public byte[] executar(ContextoRelatorioManual dados){
        if (dados == null) {
            throw new RequisicaoInvalidaException(
                    "Os dados do relatório são obrigatórios.");
        }

        return relatorioPdfGenerator.gerar(dados);
    }

    public byte[] executar(DadosRelatorioAutomatico dados){
            if (dados == null) {
                throw new RequisicaoInvalidaException(
                        "Os dados do relatório são obrigatórios."
                );
            }

            return relatorioAutomaticoPDFGerador.gerar(dados);
        }

}
