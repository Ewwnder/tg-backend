package com.tg.avisaai.application.relatorio;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.time.DayOfWeek;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;


import com.tg.avisaai.model.Categoria.Categoria;
import com.tg.avisaai.model.Categoria.CategoriaRepository;
import com.tg.avisaai.model.Ocorrencia.GrauCriticidade;
import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaRepository;
import com.tg.avisaai.model.Ocorrencia.StatusOcorrencia;
import com.tg.avisaai.model.Ocorrencia.historico.HistoricoOcorrencia;
import com.tg.avisaai.model.Relatorio.manual.DadosPorBairro;
import com.tg.avisaai.model.Relatorio.manual.DadosPorCriticidade;
import com.tg.avisaai.model.Relatorio.manual.DadosRelatorio;
import com.tg.avisaai.model.Relatorio.manual.ContextoRelatorioManual;
import com.tg.avisaai.model.Relatorio.manual.ListagemOcorrenciasCriticas;
import com.tg.avisaai.model.Relatorio.manual.OcorrenciaRelatorio;
import com.tg.avisaai.model.Relatorio.manual.PanoramaTemporal;
import com.tg.avisaai.model.Relatorio.manual.ResumoRelatorio;
import com.tg.avisaai.application.exceptions.RequisicaoInvalidaException;

@Service
public class MontarDadosRelatorioUseCase {

    private static final ZoneId ZONE =
        ZoneId.of("America/Sao_Paulo");

    private static final DateTimeFormatter FORMATO_DATA =
        DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final OcorrenciaRepository ocorrenciaRepository;
    private final CategoriaRepository categoriaRepository;

    public MontarDadosRelatorioUseCase(
        OcorrenciaRepository ocorrenciaRepository,
        CategoriaRepository categoriaRepository
    ) {
        this.ocorrenciaRepository = ocorrenciaRepository;
        this.categoriaRepository = categoriaRepository;
    }

    public DadosRelatorio executar(
        LocalDate dataInicial,
        LocalDate dataFinal,
        List<String> bairros,
        List<StatusOcorrencia> status,
        List<GrauCriticidade> grausCriticidade,
        boolean detalharBairros
    ) {

        return executarComContexto(dataInicial, dataFinal, bairros, status,
            grausCriticidade, detalharBairros, "Não informado").dados();
    }

    public ContextoRelatorioManual executarComContexto(
        LocalDate dataInicial,
        LocalDate dataFinal,
        List<String> bairros,
        List<StatusOcorrencia> status,
        List<GrauCriticidade> grausCriticidade,
        boolean detalharBairros,
        String solicitante
    ) {

        validarPeriodo(dataInicial, dataFinal);

        List<String> bairrosFiltro =
            bairros == null ? List.of() : bairros;

        List<StatusOcorrencia> statusFiltro =
            status == null ? List.of() : status;

        List<GrauCriticidade> grausFiltro =
            grausCriticidade == null ? List.of() : grausCriticidade;

        Instant inicio = dataInicial
            .atStartOfDay(ZONE)
            .toInstant();

        Instant fimExclusivo = dataFinal
            .plusDays(1)
            .atStartOfDay(ZONE)
            .toInstant();

        // 1. Buscar ocorrências conforme os filtros do relatório
        List<Ocorrencia> ocorrencias =
            ocorrenciaRepository.buscarParaRelatorio(
                inicio,
                fimExclusivo,
                bairrosFiltro,
                statusFiltro,
                grausFiltro
            );

        // 2. Buscar ocorrências para a listagem de prazos próximos.
        // Ignora os filtros de status e criticidade.
        // Mantém somente período e bairros.
        List<Ocorrencia> ocorrenciasPrazo =
            ocorrenciaRepository.buscarParaRelatorio(
                inicio,
                fimExclusivo,
                bairrosFiltro,
                List.of(),
                List.of()
            );

        // 3. Recuperar categorias em lote
        Map<String, String> categoriasPorId =
            buscarCategorias(ocorrencias, ocorrenciasPrazo);

        // 4. Preparar as ocorrências
        List<OcorrenciaRelatorio> preparadas =
            prepararOcorrencias(ocorrencias, categoriasPorId);

        List<OcorrenciaRelatorio> preparadasPrazo =
            prepararOcorrencias(ocorrenciasPrazo, categoriasPorId);

        // 5. Calcular panorama temporal
        List<PanoramaTemporal> panorama =
            calcularPanorama(
                preparadas,
                dataInicial,
                dataFinal
            );

        // 6. Calcular dados por bairro
        List<DadosPorBairro> dadosBairros =
            detalharBairros
                ? calcularDadosPorBairro(
                    preparadas,
                    preparadasPrazo,
                    bairrosFiltro,
                    dataInicial,
                    dataFinal
                )
                : List.of();

        // 7. Calcular dados por criticidade
        List<DadosPorCriticidade> dadosCriticidade =
            calcularDadosPorCriticidade(
                preparadas,
                grausFiltro
            );

        // 8. Selecionar ocorrências com prazo próximo
        List<OcorrenciaRelatorio> criticas =
            buscarOcorrenciasComPrazoProximo(preparadasPrazo);

        DadosRelatorio dados = new DadosRelatorio(
            Instant.now(),
            dataInicial,
            dataFinal,
            new ResumoRelatorio(preparadas.size()),
            panorama,
            dadosBairros,
            dadosCriticidade,
            agruparCriticas(criticas)
        );

        return new ContextoRelatorioManual(
            dados, bairrosFiltro, statusFiltro, grausFiltro, solicitante,
            preparadas.stream().collect(Collectors.groupingBy(
                o -> o.status() == null ? "Não informado" : o.status().name(),
                Collectors.counting())),
            preparadas.stream().collect(Collectors.groupingBy(
                o -> o.bairro() == null || o.bairro().isBlank()
                    ? "Não informado" : o.bairro(), Collectors.counting())),
            preparadas.stream().collect(Collectors.groupingBy(
                o -> o.grauCriticidade() == null ? "Não informado" : o.grauCriticidade().name(),
                Collectors.counting())),
            criticas
        );
    }

    private void validarPeriodo(
        LocalDate dataInicial,
        LocalDate dataFinal
    ) {
        if (dataInicial == null || dataFinal == null) {
            throw new RequisicaoInvalidaException(
                "As datas inicial e final são obrigatórias."
            );
        }

        if (dataFinal.isBefore(dataInicial)) {
            throw new RequisicaoInvalidaException(
                "A data final não pode ser anterior à data inicial."
            );
        }
    }

    private Map<String, String> buscarCategorias(
        List<Ocorrencia> ocorrencias,
        List<Ocorrencia> ocorrenciasPrazo
    ) {

        List<String> ids = new ArrayList<>();

        ocorrencias.stream()
            .map(Ocorrencia::getCategoriaId)
            .filter(id -> id != null && !id.isBlank())
            .forEach(ids::add);

        ocorrenciasPrazo.stream()
            .map(Ocorrencia::getCategoriaId)
            .filter(id -> id != null && !id.isBlank())
            .forEach(ids::add);

        List<String> idsUnicos = ids.stream()
            .distinct()
            .toList();

        if (idsUnicos.isEmpty()) {
            return Map.of();
        }

        return categoriaRepository.buscarPorIds(idsUnicos)
            .stream()
            .collect(Collectors.toMap(
                Categoria::getId,
                Categoria::getNome,
                (existente, duplicado) -> existente
            ));
    }

    private List<OcorrenciaRelatorio> prepararOcorrencias(
        List<Ocorrencia> ocorrencias,
        Map<String, String> categoriasPorId
    ) {

        return ocorrencias.stream()
            .map(ocorrencia -> {

                String categoriaId = ocorrencia.getCategoriaId();

                String categoriaNome = categoriaId == null
                    ? "Sem categoria"
                    : categoriasPorId.getOrDefault(
                        categoriaId,
                        "Categoria não encontrada"
                    );

                String bairro = ocorrencia.getLocalizacao() == null
                    ? null
                    : ocorrencia.getLocalizacao().getBairro();

                List<HistoricoOcorrencia> historico =
                    ocorrencia.getHistoricoOcorrencias();

                Instant dataConclusao = historico == null
                    ? null
                    : historico.stream()
                        .filter(item ->
                            item.getStatus() == StatusOcorrencia.CONCLUIDO
                            && item.getDataEnvio() != null
                        )
                        .map(HistoricoOcorrencia::getDataEnvio)
                        .max(Comparator.naturalOrder())
                        .orElse(null);

                Instant ultimaAtualizacao = historico == null
                    ? null
                    : historico.stream()
                        .filter(item -> item.getDataEnvio() != null)
                        .map(HistoricoOcorrencia::getDataEnvio)
                        .max(Comparator.naturalOrder())
                        .orElse(null);

                return new OcorrenciaRelatorio(
                    ocorrencia.getId(),
                    ocorrencia.getDescricao(),
                    categoriaId,
                    categoriaNome,
                    bairro,
                    ocorrencia.getStatusOcorrencia(),
                    ocorrencia.getGrauCriticidade(),
                    ocorrencia.getDataOcorrencia(),
                    ocorrencia.getDataEstimadaSolucao(),
                    dataConclusao,
                    ultimaAtualizacao
                );
            })
            .toList();
    }

    private List<PanoramaTemporal> calcularPanorama(
        List<OcorrenciaRelatorio> ocorrencias,
        LocalDate dataInicial,
        LocalDate dataFinal
    ) {

        long dias = ChronoUnit.DAYS.between(
            dataInicial,
            dataFinal
        ) + 1;

        String tipoAgrupamento;

        if (dias <= 30) {
            tipoAgrupamento = "DIARIO";
        } else if (dias <= 84) {
            tipoAgrupamento = "SEMANAL";
        } else {
            tipoAgrupamento = "MENSAL";
        }

        Map<LocalDate, Long> contagem = new java.util.TreeMap<>();

        for (
            LocalDate data = dataInicial;
            !data.isAfter(dataFinal);
            data = data.plusDays(1)
        ) {
            contagem.put(data, 0L);
        }

        for (OcorrenciaRelatorio ocorrencia : ocorrencias) {

            if (ocorrencia.dataOcorrencia() == null) {
                continue;
            }

            LocalDate data = ocorrencia.dataOcorrencia()
                .atZone(ZONE)
                .toLocalDate();

            if (!data.isBefore(dataInicial)
                && !data.isAfter(dataFinal)) {

                contagem.merge(data, 1L, Long::sum);
            }
        }

        if (tipoAgrupamento.equals("DIARIO")) {
            return contagem.entrySet()
                .stream()
                .map(entry -> new PanoramaTemporal(
                    entry.getKey().format(FORMATO_DATA),
                    entry.getKey(),
                    entry.getKey(),
                    entry.getValue()
                ))
                .toList();
        }

        Map<LocalDate, Long> agrupado = new java.util.TreeMap<>();

        if (tipoAgrupamento.equals("SEMANAL")) {

            contagem.forEach((data, quantidade) -> {
                LocalDate inicioSemana = data.with(
                    TemporalAdjusters.previousOrSame(
                        DayOfWeek.MONDAY
                    )
                );

                agrupado.merge(
                    inicioSemana,
                    quantidade,
                    Long::sum
                );
            });

        } else {

            contagem.forEach((data, quantidade) -> {
                LocalDate inicioMes = data.withDayOfMonth(1);

                agrupado.merge(
                    inicioMes,
                    quantidade,
                    Long::sum
                );
            });
        }

        return agrupado.entrySet()
            .stream()
            .map(entry -> {

                LocalDate inicioPeriodo = entry.getKey();

                LocalDate fimPeriodo;

                if (tipoAgrupamento.equals("SEMANAL")) {
                    fimPeriodo = inicioPeriodo.plusDays(6);
                } else {
                    fimPeriodo = inicioPeriodo
                        .with(TemporalAdjusters.lastDayOfMonth());
                }

                LocalDate inicioExibicao =
                    inicioPeriodo.isBefore(dataInicial)
                        ? dataInicial
                        : inicioPeriodo;

                LocalDate fimExibicao =
                    fimPeriodo.isAfter(dataFinal)
                        ? dataFinal
                        : fimPeriodo;

                String descricao = inicioExibicao.format(FORMATO_DATA)
                    + " até "
                    + fimExibicao.format(FORMATO_DATA);

                if (tipoAgrupamento.equals("MENSAL")) {
                    descricao = inicioPeriodo.format(
                        DateTimeFormatter.ofPattern("MM/yyyy")
                    );
                }

                return new PanoramaTemporal(
                    descricao,
                    inicioExibicao,
                    fimExibicao,
                    entry.getValue()
                );
            })
            .toList();
    }

    private List<DadosPorBairro> calcularDadosPorBairro(
        List<OcorrenciaRelatorio> ocorrencias,
        List<OcorrenciaRelatorio> ocorrenciasPrazo,
        List<String> bairrosSelecionados,
        LocalDate dataInicial,
        LocalDate dataFinal
    ) {

        List<String> bairros;

        if (bairrosSelecionados != null
            && !bairrosSelecionados.isEmpty()) {

            bairros = bairrosSelecionados.stream()
                .distinct()
                .toList();

        } else {

            bairros = ocorrencias.stream()
                .map(OcorrenciaRelatorio::bairro)
                .filter(bairro -> bairro != null && !bairro.isBlank())
                .distinct()
                .sorted()
                .toList();
        }

        return bairros.stream()
            .map(bairro -> {

                List<OcorrenciaRelatorio> doBairro =
                    ocorrencias.stream()
                        .filter(o -> bairro.equals(o.bairro()))
                        .toList();

                List<OcorrenciaRelatorio> criticasDoBairro =
                    buscarOcorrenciasComPrazoProximo(
                        ocorrenciasPrazo.stream()
                            .filter(o -> bairro.equals(o.bairro()))
                            .toList()
                    );

                Map<StatusOcorrencia, Long> status =
                    new EnumMap<>(StatusOcorrencia.class);

                for (StatusOcorrencia s : StatusOcorrencia.values()) {
                    status.put(
                        s,
                        doBairro.stream()
                            .filter(o -> o.status() == s)
                            .count()
                    );
                }

                LocalDate diaMais =
                    encontrarDiaExtremo(
                        doBairro,
                        dataInicial,
                        dataFinal,
                        true
                    );

                LocalDate diaMenos =
                    encontrarDiaExtremo(
                        doBairro,
                        dataInicial,
                        dataFinal,
                        false
                    );

                return new DadosPorBairro(
                    bairro,
                    doBairro.size(),
                    status,
                    diaMais,
                    diaMenos,
                    agruparCriticas(criticasDoBairro)
                );
            })
            .toList();
    }

    private LocalDate encontrarDiaExtremo(
        List<OcorrenciaRelatorio> ocorrencias,
        LocalDate dataInicial,
        LocalDate dataFinal,
        boolean maior
    ) {

        if (ocorrencias.isEmpty()) {
            return null;
        }

        Map<LocalDate, Long> contagem = new java.util.TreeMap<>();

        for (
            LocalDate data = dataInicial;
            !data.isAfter(dataFinal);
            data = data.plusDays(1)
        ) {
            contagem.put(data, 0L);
        }

        ocorrencias.stream()
            .filter(o -> o.dataOcorrencia() != null)
            .forEach(o -> {
                LocalDate data = o.dataOcorrencia()
                    .atZone(ZONE)
                    .toLocalDate();

                if (contagem.containsKey(data)) {
                    contagem.merge(data, 1L, Long::sum);
                }
            });

       Comparator<Map.Entry<LocalDate, Long>> comparator =
            Comparator.comparingLong(
                (Map.Entry<LocalDate, Long> entry) -> entry.getValue()
            ).thenComparing(
                entry -> entry.getKey()
            );

        return (maior
            ? contagem.entrySet().stream().max(comparator)
            : contagem.entrySet().stream().min(comparator))
            .map(Map.Entry::getKey)
            .orElse(null);
    }

    private List<DadosPorCriticidade> calcularDadosPorCriticidade(
        List<OcorrenciaRelatorio> ocorrencias,
        List<GrauCriticidade> grausSelecionados
    ) {

        List<GrauCriticidade> graus =
            grausSelecionados != null && !grausSelecionados.isEmpty()
                ? grausSelecionados.stream().distinct().toList()
                : List.of(GrauCriticidade.values());

        return graus.stream()
            .map(grau -> {

                List<OcorrenciaRelatorio> doGrau =
                    ocorrencias.stream()
                        .filter(o -> o.grauCriticidade() == grau)
                        // Arquivadas não entram nesta análise
                        .filter(o -> o.status() != StatusOcorrencia.ARQUIVADO)
                        .toList();

                long dentro = doGrau.stream()
                    .filter(o ->
                        o.status() == StatusOcorrencia.CONCLUIDO
                        && o.dataConclusao() != null
                        && o.dataEstimadaSolucao() != null
                        && !o.dataConclusao().isAfter(
                            o.dataEstimadaSolucao()
                        )
                    )
                    .count();

                long fora = doGrau.stream()
                    .filter(o ->
                        o.status() == StatusOcorrencia.CONCLUIDO
                        && o.dataConclusao() != null
                        && o.dataEstimadaSolucao() != null
                        && o.dataConclusao().isAfter(
                            o.dataEstimadaSolucao()
                        )
                    )
                    .count();

                long naoConcluidas = doGrau.stream()
                    .filter(o ->
                        o.status() == StatusOcorrencia.PENDENTE
                        || o.status() == StatusOcorrencia.EM_ANDAMENTO
                    )
                    .count();

                long total = dentro + fora + naoConcluidas;

                return new DadosPorCriticidade(
                    grau,
                    total,
                    dentro,
                    fora,
                    naoConcluidas
                );
            })
            .toList();
    }

    private List<OcorrenciaRelatorio> buscarOcorrenciasComPrazoProximo(
        List<OcorrenciaRelatorio> ocorrencias
    ) {

        LocalDate hoje = LocalDate.now(ZONE);
        LocalDate limite = hoje.plusDays(7);

        Instant limiteExclusivo = limite
            .plusDays(1)
            .atStartOfDay(ZONE)
            .toInstant();

        return ocorrencias.stream()
            .filter(o -> o.status() == StatusOcorrencia.PENDENTE
                || o.status() == StatusOcorrencia.EM_ANDAMENTO)
            .filter(o -> o.dataEstimadaSolucao() != null)
            .filter(o ->
                o.dataEstimadaSolucao().isBefore(limiteExclusivo)
            )
            .sorted(
                Comparator.comparingInt(
                    (OcorrenciaRelatorio o) ->
                        o.grauCriticidade() == null
                            ? -1
                            : o.grauCriticidade().ordinal()
                ).reversed()
                .thenComparing(
                    OcorrenciaRelatorio::dataEstimadaSolucao,
                    Comparator.nullsLast(Comparator.naturalOrder())
                )
            )
            .toList();
    }

    private ListagemOcorrenciasCriticas agruparCriticas(
        List<OcorrenciaRelatorio> ocorrencias
    ) {

        return new ListagemOcorrenciasCriticas(
            filtrarPorGrau(ocorrencias, GrauCriticidade.URGENTE),
            filtrarPorGrau(ocorrencias, GrauCriticidade.ALTA),
            filtrarPorGrau(ocorrencias, GrauCriticidade.MEDIA),
            filtrarPorGrau(ocorrencias, GrauCriticidade.BAIXA)
        );
    }

    private List<OcorrenciaRelatorio> filtrarPorGrau(
        List<OcorrenciaRelatorio> ocorrencias,
        GrauCriticidade grau
    ) {

        return ocorrencias.stream()
            .filter(o -> o.grauCriticidade() == grau)
            .toList();
    }
}
