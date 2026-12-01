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

    String caminho = "/relatorios/relatorio-manual_novo.jrxml";

    System.out.println("========== DIAGNÓSTICO JASPER ==========");
    System.out.println("Versão Jasper: "
            + JasperCompileManager.class.getPackage()
                    .getImplementationVersion());

    try (InputStream arquivo = getClass().getResourceAsStream(caminho)) {

        if (arquivo == null) {
            throw new IllegalStateException(
                    "Template não encontrado: " + caminho
            );
        }

        // 1. Carregar o JRXML
        JasperReport relatorio = JasperCompileManager.compileReport(arquivo);

        System.out.println("JRXML compilado com sucesso!");

        // 2. Preparar os parâmetros
        Map<String, Object> parametros = new HashMap<>();

        parametros.put("DATA_INICIAL",
                dados.dataInicial().format(FORMATO_DATA));

        parametros.put("DATA_FINAL",
                dados.dataFinal().format(FORMATO_DATA));

        parametros.put("DATA_GERACAO",
                dados.dataGeracao()
                        .atZone(ZONE)
                        .format(FORMATO_DATA_HORA));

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

        // 3. Preencher o relatório
        JasperPrint jasperPrint = JasperFillManager.fillReport(
                relatorio,
                parametros,
                new JREmptyDataSource(1)
        );

        System.out.println("Relatório preenchido com sucesso!");

        // 4. Exportar para PDF
        byte[] pdf = JasperExportManager.exportReportToPdf(jasperPrint);

        if (pdf == null || pdf.length == 0) {
            throw new IllegalStateException(
                    "O JasperReports não gerou o conteúdo do PDF."
            );
        }

        System.out.println("PDF gerado com sucesso. Tamanho: "
                + pdf.length + " bytes");

        return pdf;

    } catch (JRException e) {

        System.err.println("========== ERRO JASPER ==========");

        Throwable causa = e;

        while (causa != null) {
            System.err.println(
                    causa.getClass().getName() + ": " + causa.getMessage()
            );
            causa = causa.getCause();
        }

        e.printStackTrace();

        throw new RuntimeException(
                "Erro ao gerar o relatório PDF.", e
        );

    } catch (java.io.IOException e) {

        throw new RuntimeException(
                "Erro ao carregar o modelo do relatório.", e
        );
    }
}

}
