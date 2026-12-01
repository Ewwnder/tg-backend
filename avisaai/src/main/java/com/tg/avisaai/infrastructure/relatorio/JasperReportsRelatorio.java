package com.tg.avisaai.infrastructure.relatorio;

import java.io.InputStream;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.tg.avisaai.model.Relatorio.DadosRelatorio;
import com.tg.avisaai.model.Relatorio.RelatorioPDFGerador;

import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRSaver;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;

@Component 
public class JasperReportsRelatorio implements RelatorioPDFGerador{

    private static final ZoneId ZONE =
            ZoneId.of("America/Sao_Paulo");

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final DateTimeFormatter FORMATO_DATA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    public byte[] gerar(DadosRelatorio dados) {
        try (InputStream arquivo = getClass()
                .getResourceAsStream("/relatorios/relatorio-manual_novo.jrxml")) {

            if (arquivo == null) {
                throw new IllegalStateException(
                        "Modelo relatorio-manual.jrxml não encontrado."
                );
            }
        JasperReport relatorio;

        try {
                relatorio = JasperCompileManager.compileReport(arquivo);
                JRSaver.saveObject(relatorio, "relatorio_manual.jasper");
        } catch (JRException e) {
                e.printStackTrace();
                throw new RuntimeException(
                        "Falha ao compilar o template relatorio-manual.jrxml. "
                        + "Verifique a compatibilidade do XML com JasperReports 7.0.3.",
                        e
                );
        }

            Map<String, Object> parametros = new HashMap<>();

            parametros.put("DATA_INICIAL",
                    dados.dataInicial().format(FORMATO_DATA));

            parametros.put("DATA_FINAL",
                    dados.dataFinal().format(FORMATO_DATA));

            parametros.put("DATA_GERACAO",
                    FORMATO_DATA_HORA.format(
                            dados.dataGeracao().atZone(ZONE)
                    ));

            parametros.put("TOTAL_OCORRENCIAS",
                    dados.resumo().totalOcorrencias());

            List<Map<String, Object>> panorama = dados.panoramaTemporal()
                        .stream()
                        .map(item -> {
                        Map<String, Object> linha = new HashMap<>();

                        linha.put("periodo", item.periodo());
                        linha.put("quantidade", item.quantidade());

                        return linha;
                        })
                        .toList();

                parametros.put("PANORAMA_TEMPORAL", panorama);        

            JasperPrint resultado = JasperFillManager.fillReport(
                    relatorio,
                    parametros,
                    new JREmptyDataSource(1)
            );

         
            return JasperExportManager.exportReportToPdf(resultado);

        } catch (JRException e) {
        e.printStackTrace();

            throw new RuntimeException(
                    "Erro ao gerar o PDF do relatório: " + e.getMessage(),
                    e
            );

        } catch (java.io.IOException e) {

            throw new RuntimeException(
                    "Erro ao carregar o modelo do relatório.",
                    e
            );
        }
    }

}
