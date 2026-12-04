package com.tg.avisaai.infrastructure.relatorio;

import java.io.InputStream;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.tg.avisaai.application.exceptions.ExternalResourceException;
import com.tg.avisaai.model.Relatorio.automatico.DadosRelatorioAutomatico;
import com.tg.avisaai.model.Relatorio.automatico.RelatorioAutomaticoPDFGerador;
import com.tg.avisaai.model.Relatorio.manual.ContextoRelatorioManual;
import com.tg.avisaai.model.Relatorio.manual.DadosRelatorio;
import com.tg.avisaai.model.Relatorio.manual.RelatorioPDFGerador;

import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.engine.util.JRSaver;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;

@Component 
public class JasperReportsRelatorio implements RelatorioPDFGerador, RelatorioAutomaticoPDFGerador{

    private static final ZoneId ZONE =
            ZoneId.of("America/Sao_Paulo");

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");



    private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss").withZone(ZoneId.of("America/Sao_Paulo"));

 
@Override
public byte[] gerar(ContextoRelatorioManual contexto) {

    DadosRelatorio dados = contexto.dados();

    String caminho = "/relatorios/relatorio-manual_novo.jrxml";

    System.out.println("========== DIAGNÓSTICO JASPER ==========");

    System.out.println(
        "Versão Jasper: " +
        JasperCompileManager.class.getPackage()
            .getImplementationVersion()
    );

    try (
        InputStream arquivo =
            getClass().getResourceAsStream(caminho)
    ) {

        if (arquivo == null) {
            throw new ExternalResourceException(
                "Template não encontrado: " + caminho
            );
        }

        JasperReport relatorio =
            JasperCompileManager.compileReport(arquivo);

        Map<String, Object> parametros = new HashMap<>();

        // =============================================
        // DADOS GERAIS
        // =============================================

        parametros.put(
            "DATA_INICIAL",
            dados.dataInicial().format(FORMATO_DATA)
        );

        parametros.put(
            "DATA_FINAL",
            dados.dataFinal().format(FORMATO_DATA)
        );

        parametros.put(
            "DATA_GERACAO",
            dados.dataGeracao()
                .atZone(ZONE)
                .format(FORMATO_DATA_HORA)
        );

        parametros.put(
            "TOTAL_OCORRENCIAS",
            Long.valueOf(dados.resumo().totalOcorrencias())
        );

        parametros.put(
            "SOLICITANTE",
            contexto.solicitante()
        );

        // =============================================
        // FILTROS SELECIONADOS
        // =============================================

        parametros.put(
            "FILTRO_BAIRROS",
            formatarFiltro(contexto.bairros())
        );

        parametros.put(
            "FILTRO_STATUS",
            formatarFiltro(contexto.status())
        );

        parametros.put(
            "FILTRO_CRITICIDADES",
            formatarFiltro(contexto.grausCriticidade())
        );

        // =============================================
        // PANORAMA TEMPORAL
        // =============================================

        List<Map<String, Object>> panorama =
            dados.panoramaTemporal()
                .stream()
                .map(item -> {

                    Map<String, Object> linha = new HashMap<>();

                    linha.put(
                        "periodo",
                        item.periodo()
                    );

                    linha.put(
                        "quantidade",
                        Long.valueOf(item.quantidade())
                    );

                    return linha;
                })
                .toList();

        parametros.put(
            "PANORAMA_TEMPORAL",
            panorama
        );

        // =============================================
        // DISTRIBUIÇÃO POR STATUS
        // =============================================

        parametros.put(
            "DADOS_POR_STATUS",
            converterAgrupamento(
                contexto.porStatus(),
                true
            )
        );

        // =============================================
        // DISTRIBUIÇÃO POR BAIRRO
        // =============================================

        parametros.put(
            "DADOS_POR_BAIRRO",
            converterAgrupamento(
                contexto.porBairro(),
                false
            )
        );

        // =============================================
        // DISTRIBUIÇÃO POR CRITICIDADE
        // =============================================

        parametros.put(
            "DADOS_POR_CRITICIDADE",
            converterAgrupamento(
                contexto.porCriticidade(),
                true
            )
        );

        // =============================================
        // OCORRÊNCIAS COM PRAZO PRÓXIMO OU ATRASADO
        // =============================================

        List<Map<String, Object>> criticas =
            contexto.criticas()
                .stream()
                .map(item -> {

                    Map<String, Object> linha = new HashMap<>();

                    linha.put(
                        "rotulo",
                        item.id() + " | " +
                        item.categoriaNome() + " | " +
                        formatarRotulo(
                            String.valueOf(item.grauCriticidade())
                        ) + " | " +
                        (item.bairro() == null
                            ? "Bairro não informado"
                            : item.bairro())
                    );

                    linha.put(
                        "prazo",
                        item.dataEstimadaSolucao()
                            .atZone(ZONE)
                            .format(FORMATO_DATA)
                    );

                    return linha;
                })
                .toList();

        parametros.put(
            "OCORRENCIAS_CRITICAS",
            criticas
        );

        // =============================================
        // PREENCHER O RELATÓRIO
        // =============================================

        JasperPrint jasperPrint =
            JasperFillManager.fillReport(
                relatorio,
                parametros,
                new JREmptyDataSource(1)
            );

        // =============================================
        // EXPORTAR PDF
        // =============================================

        byte[] pdf =
            JasperExportManager.exportReportToPdf(jasperPrint);

        if (pdf == null || pdf.length == 0) {

            throw new ExternalResourceException(
                "O JasperReports não gerou o conteúdo do PDF."
            );
        }

        System.out.println(
            "Relatório manual gerado com sucesso. Tamanho: "
            + pdf.length + " bytes."
        );

        return pdf;

    } catch (JRException e) {

        e.printStackTrace();

        throw new ExternalResourceException(
            "Erro ao gerar o relatório PDF."
        );

    } catch (java.io.IOException e) {

        e.printStackTrace();

        throw new ExternalResourceException(
            "Erro ao carregar o modelo do relatório."
        );
    }
}

    private JasperReport compilado;

    private synchronized JasperReport template() throws Exception {
        if (compilado == null) {
            try (InputStream in = getClass().getResourceAsStream("/relatorios/relatorio-automatico.jrxml")) {
                if (in == null) throw new ExternalResourceException("Template relatorio-automatico.jrxml não encontrado");
                compilado = JasperCompileManager.compileReport(in);
            }
        }
        return compilado;
    }

    @Override
    public byte[] gerar(DadosRelatorioAutomatico d) {
        try {
            Map<String,Object> p = new HashMap<>();
            p.put("REFERENCIA", d.dataReferencia().format(FORMATO_DATA));
            p.put("GERACAO", FORMATO_DATA_HORA.format(d.dataGeracao()));
            p.put("EXCLUSAO", d.dataExclusao().format(FORMATO_DATA));
            p.put("NOVAS", d.novas()); p.put("ABERTAS", d.abertas());
            p.put("CRITICAS", d.criticas()); p.put("VENCIDAS", d.vencidas());
            p.put("CONCLUIDAS", d.concluidas()); p.put("NO_PRAZO", d.noPrazo());
            p.put("ATRASADAS", d.atrasadas()); p.put("SEM_PRAZO", d.semPrazo());
            p.put("ARQUIVADAS", d.arquivadas()); p.put("EXCLUSOES", d.exclusoes());
            List<Map<String,?>> linhas = new ArrayList<>();
            for (var linha : d.linhas()) linhas.add(Map.of("secao", linha.secao(), "grupo", linha.grupo(), "titulo", linha.titulo(), "texto", linha.texto()));
            JasperPrint print = JasperFillManager.fillReport(template(), p, new JRMapCollectionDataSource(linhas));
            byte[] pdf = JasperExportManager.exportReportToPdf(print);
            if (pdf == null || pdf.length == 0) throw new ExternalResourceException("PDF vazio");
            return pdf;
        } catch (Exception e) {
            throw new ExternalResourceException("Falha ao gerar relatório automático do AvisaAí");
        }
    }


    private String formatarFiltro(Collection<?> valores) {

    if (valores == null || valores.isEmpty()) {
        return "Todos";
    }

    return valores.stream()
        .filter(Objects::nonNull)
        .map(valor ->
            valor instanceof Enum<?> enumeracao
                ? formatarRotulo(enumeracao.name())
                : valor.toString()
        )
        .distinct()
        .collect(Collectors.joining(", "));
}

private List<Map<String, Object>> converterAgrupamento(
        Map<String, Long> agrupamento,
        boolean formatarEnum) {

    if (agrupamento == null || agrupamento.isEmpty()) {
        return List.of();
    }

    return agrupamento.entrySet()
        .stream()
        .sorted(
            Map.Entry.<String, Long>comparingByValue()
                .reversed()
                .thenComparing(Map.Entry.comparingByKey())
        )
        .map(item -> {

            Map<String, Object> linha = new HashMap<>();

            linha.put(
                "rotulo",
                formatarEnum
                    ? formatarRotulo(item.getKey())
                    : item.getKey()
            );

            linha.put(
                "quantidade",
                item.getValue()
            );

            return linha;
        })
        .toList();
}

private String formatarRotulo(String valor) {

    if (valor == null) {
        return "Não informado";
    }

    return switch (valor) {

        case "PENDENTE" -> "Pendente";

        case "EM_ANDAMENTO" -> "Em andamento";

        case "CONCLUIDO", "CONCLUIDA" -> "Concluída";

        case "ARQUIVADO", "ARQUIVADA" -> "Arquivada";

        case "BAIXA" -> "Baixa";

        case "MEDIA" -> "Média";

        case "ALTA" -> "Alta";

        case "URGENTE" -> "Urgente";

        default -> valor;
    };
}
}
