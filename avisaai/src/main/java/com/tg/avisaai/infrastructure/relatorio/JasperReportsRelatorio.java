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
            + net.sf.jasperreports.engine.JasperCompileManager.class
                    .getPackage().getImplementationVersion());

    System.out.println("Local do template: "
            + getClass().getResource(caminho));

    try (InputStream arquivo = getClass().getResourceAsStream(caminho)) {

        if (arquivo == null) {
            throw new IllegalStateException(
                    "Template não encontrado: " + caminho
            );
        }

        System.out.println("Arquivo encontrado. Iniciando leitura...");

        // Primeiro testa somente a leitura do XML.
        net.sf.jasperreports.engine.design.JasperDesign design =
                net.sf.jasperreports.engine.xml.JRXmlLoader.load(arquivo);

        System.out.println("XML carregado com sucesso!");

        // Depois testa a compilação.
        JasperReport relatorio =
                JasperCompileManager.compileReport(design);

        System.out.println("JRXML compilado com sucesso!");

        // O restante do preenchimento e exportação permanece aqui.
        // Reutilize seu código atual de parâmetros e JasperFillManager.

        return null; // Remova após recolocar o restante do método.

    } catch (JRException  e) {

        
        System.err.println("========== ERRO JASPER ==========");

        Throwable causa = e;

        while (causa != null) {
                System.err.println(
                causa.getClass().getName() + ": " + causa.getMessage()
                );

                causa = causa.getCause();
        }

        System.err.println("========== STACK TRACE ==========");
        e.printStackTrace();

        throw new RuntimeException(
                "Erro ao carregar ou compilar o relatório.", e
        );

        } catch (java.io.IOException e) {

        throw new RuntimeException(
                "Erro ao carregar o modelo do relatório.", e
        );
    }
}
}
