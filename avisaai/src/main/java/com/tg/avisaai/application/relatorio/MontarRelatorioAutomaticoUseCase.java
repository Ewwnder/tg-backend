package com.tg.avisaai.application.relatorio;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import com.tg.avisaai.model.Categoria.Categoria;
import com.tg.avisaai.model.Categoria.CategoriaRepository;
import com.tg.avisaai.model.Ocorrencia.*;
import com.tg.avisaai.model.Ocorrencia.historico.HistoricoOcorrencia;
import com.tg.avisaai.model.Relatorio.automatico.DadosRelatorioAutomatico;
import com.tg.avisaai.model.Relatorio.automatico.DadosRelatorioAutomatico.Linha;

@Service
public class MontarRelatorioAutomaticoUseCase {
    private static final ZoneId ZONE = ZoneId.of("America/Sao_Paulo");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZONE);
    private static final List<StatusOcorrencia> ABERTAS = List.of(StatusOcorrencia.PENDENTE, StatusOcorrencia.EM_ANDAMENTO);
    private final OcorrenciaRepository ocorrencias;
    private final CategoriaRepository categorias;

    public MontarRelatorioAutomaticoUseCase(OcorrenciaRepository ocorrencias, CategoriaRepository categorias) {
        this.ocorrencias = ocorrencias;
        this.categorias = categorias;
    }

    public DadosRelatorioAutomatico executar() { return executar(Instant.now()); }

    public DadosRelatorioAutomatico executar(Instant agora) {
        LocalDate hoje = agora.atZone(ZONE).toLocalDate();
        LocalDate ontem = hoje.minusDays(1);
        LocalDate amanha = hoje.plusDays(1);
        Instant inicio = ontem.atStartOfDay(ZONE).toInstant();
        Instant fim = hoje.atStartOfDay(ZONE).toInstant();
        Instant inicio30 = hoje.minusDays(30).atStartOfDay(ZONE).toInstant();
        // Até o final do dia D+7, inclusive. Atrasadas também entram.
        Instant limiteCritico = hoje.plusDays(8).atStartOfDay(ZONE).toInstant();
        Instant corteHoje = hoje.atTime(3,0).atZone(ZONE).toInstant().minus(30, ChronoUnit.DAYS);
        Instant corteAmanha = amanha.atTime(3,0).atZone(ZONE).toInstant().minus(30, ChronoUnit.DAYS);

        List<Ocorrencia> novas = ocorrencias.buscarOcorrenciasRegistradasNoPeriodo(inicio, fim);
        List<Ocorrencia> recentes = ocorrencias.buscarOcorrenciasRegistradasNoPeriodo(inicio30, fim);
        // Consulta das abertas de qualquer data, sem depender do limite inferior
        // eventualmente aplicado por buscarOcorrenciasCriticas.
        List<Ocorrencia> abertas = ocorrencias.buscarParaRelatorio(Instant.EPOCH, agora.plusMillis(1),
                List.of(), ABERTAS, List.of()).stream()
                .filter(o -> ABERTAS.contains(o.getStatusOcorrencia())).toList();
        List<Ocorrencia> criticas = abertas.stream()
                .filter(o -> o.getDataEstimadaSolucao() != null && o.getDataEstimadaSolucao().isBefore(limiteCritico))
                .sorted(Comparator.comparing(Ocorrencia::getDataEstimadaSolucao)).toList();
        List<Ocorrencia> concluidas = finalizadas(StatusOcorrencia.CONCLUIDO, inicio, fim);
        List<Ocorrencia> arquivadas = finalizadas(StatusOcorrencia.ARQUIVADO, inicio, fim);
        List<Ocorrencia> concluidas30 = finalizadas(StatusOcorrencia.CONCLUIDO, inicio30, fim);
        List<Ocorrencia> exclusoes = ocorrencias.buscarOcorrenciasParaExcluirNoDia(corteAmanha).stream()
                .filter(o -> o.getStatusOcorrencia() == StatusOcorrencia.CONCLUIDO || o.getStatusOcorrencia() == StatusOcorrencia.ARQUIVADO)
                .filter(o -> { Instant d = dataFinalizacao(o); return d != null && d.isAfter(corteHoje) && !d.isAfter(corteAmanha); })
                .sorted(Comparator.comparing(MontarRelatorioAutomaticoUseCase::dataFinalizacao)).toList();

        Set<String> ids = new HashSet<>();
        for (List<Ocorrencia> lista : List.of(novas, recentes, abertas, concluidas, arquivadas, concluidas30, exclusoes)) {
            for (Ocorrencia o : lista) if (o.getCategoriaId() != null && !o.getCategoriaId().isBlank()) ids.add(o.getCategoriaId());
        }
        Map<String,String> nomes = new HashMap<>();
        if (!ids.isEmpty()) for (Categoria c : categorias.buscarPorIds(new ArrayList<>(ids)))
            nomes.put(c.getId(), valor(c.getNome()));
        Function<Ocorrencia,String> categoria = o -> nomes.getOrDefault(o.getCategoriaId(), "Categoria não localizada");

        long vencidas = criticas.stream().filter(o -> o.getDataEstimadaSolucao().isBefore(agora)).count();
        long noPrazo = concluidas.stream().filter(o -> prazo(o).equals("Dentro do prazo")).count();
        long atrasadas = concluidas.stream().filter(o -> prazo(o).equals("Fora do prazo")).count();
        long semPrazo = concluidas.size() - noPrazo - atrasadas;
        List<Linha> linhas = new ArrayList<>();

        String secao = "01 | Novas ocorrências — " + novas.size();
        Map<String,List<Ocorrencia>> porCategoria = novas.stream().collect(Collectors.groupingBy(categoria, TreeMap::new, Collectors.toList()));
        for (var entrada : porCategoria.entrySet()) {
            String grupo = entrada.getKey() + " • " + entrada.getValue().size() + " registro(s)";
            entrada.getValue().stream().sorted(Comparator.comparing(Ocorrencia::getDataOcorrencia, Comparator.nullsLast(Comparator.naturalOrder())))
                .forEach(o -> linhas.add(new Linha("01 | Novas ocorrências — " + novas.size(), grupo, "ID: " + valor(o.getId()),
                    "Registro: " + data(o.getDataOcorrencia()) + " | " + valor(o.getStatusOcorrencia()) + " | " + valor(o.getGrauCriticidade())
                    + "\nLocal: " + endereco(o) + "\nDescrição: " + valor(o.getDescricao()))));
        }
        vazio(linhas, secao, novas.isEmpty(), "Nenhuma ocorrência registrada no dia de referência.");

        secao = "02 | Prazos críticos — " + criticas.size();
        for (Ocorrencia o : criticas) {
            String situacao = o.getDataEstimadaSolucao().isBefore(agora) ? "VENCIDO" :
                    o.getDataEstimadaSolucao().atZone(ZONE).toLocalDate().equals(hoje) ? "VENCE HOJE" : "PRÓXIMOS 7 DIAS";
            linhas.add(new Linha(secao, "Ordem crescente de prazo", situacao + " | " + categoria.apply(o) + " | ID: " + valor(o.getId()),
                    "Prazo: " + data(o.getDataEstimadaSolucao()) + " | " + valor(o.getGrauCriticidade()) + " | " + valor(o.getStatusOcorrencia())
                    + "\nRegistro: " + data(o.getDataOcorrencia()) + " | Último histórico: " + data(ultimaAtualizacao(o))
                    + "\nLocal: " + endereco(o) + "\nDescrição: " + valor(o.getDescricao())));
        }
        vazio(linhas, secao, criticas.isEmpty(), "Nenhum prazo crítico identificado.");

        secao = "03 | Concluídas — " + concluidas.size();
        for (Ocorrencia o : concluidas) linhas.add(new Linha(secao, "Soluções do dia de referência", categoria.apply(o) + " | ID: " + valor(o.getId()),
                "Registro: " + data(o.getDataOcorrencia()) + " | Conclusão: " + data(dataFinalizacao(o))
                + "\nPrazo previsto: " + data(o.getDataEstimadaSolucao()) + " | " + prazo(o)));
        vazio(linhas, secao, concluidas.isEmpty(), "Nenhuma ocorrência concluída no dia de referência.");

        secao = "04 | Arquivadas — " + arquivadas.size();
        for (Ocorrencia o : arquivadas) linhas.add(new Linha(secao, "Arquivamento não representa solução", categoria.apply(o) + " | ID: " + valor(o.getId()),
                "Registro: " + data(o.getDataOcorrencia()) + " | Arquivamento: " + data(dataFinalizacao(o))));
        vazio(linhas, secao, arquivadas.isEmpty(), "Nenhuma ocorrência arquivada no dia de referência.");

        secao = "05 | Exclusões programadas — " + exclusoes.size();
        String aviso = "Previsão: " + amanha.format(DATA) + " às 03h; depende da rotina de retenção";
        for (Ocorrencia o : exclusoes) linhas.add(new Linha(secao, aviso, categoria.apply(o) + " | ID: " + valor(o.getId()),
                "Status: " + valor(o.getStatusOcorrencia()) + " | Criticidade: " + valor(o.getGrauCriticidade())
                + "\nRegistro: " + data(o.getDataOcorrencia()) + " | Finalização: " + data(dataFinalizacao(o))
                + "\n" + (o.getStatusOcorrencia() == StatusOcorrencia.CONCLUIDO ? prazo(o) : "Arquivada — prazo de solução não avaliado")));
        vazio(linhas, secao, exclusoes.isEmpty(), "Nenhuma exclusão prevista para " + amanha.format(DATA) + " às 03h.");

        secao = "06 | Indicadores para gestão";
        long semAtualizacao = abertas.stream().filter(o -> { Instant d = ultimaAtualizacao(o); return d != null && d.isBefore(agora.minus(7, ChronoUnit.DAYS)); }).count();
        long semEstimativa = abertas.stream().filter(o -> o.getDataEstimadaSolucao() == null).count();
        long dentro30 = concluidas30.stream().filter(o -> prazo(o).equals("Dentro do prazo")).count();
        long fora30 = concluidas30.stream().filter(o -> prazo(o).equals("Fora do prazo")).count();
        long avaliaveis = dentro30 + fora30;
        String taxa = avaliaveis == 0 ? "Sem conclusões avaliáveis" : String.format(Locale.forLanguageTag("pt-BR"), "%.1f%% (%d/%d)", 100.0*dentro30/avaliaveis, dentro30, avaliaveis);
        OptionalDouble media = concluidas30.stream().filter(o -> o.getDataOcorrencia() != null && !dataFinalizacao(o).isBefore(o.getDataOcorrencia()))
                .mapToDouble(o -> Duration.between(o.getDataOcorrencia(), dataFinalizacao(o)).toSeconds()/86400.0).average();
        String periodo = hoje.minusDays(30).format(DATA) + " a " + ontem.format(DATA);
        linhas.add(new Linha(secao, "Estoque atual", "Acompanhamento operacional",
                "Abertas: " + abertas.size() + " | Sem atualização há mais de 7 dias: " + semAtualizacao + "\nSem previsão de solução: " + semEstimativa));
        linhas.add(new Linha(secao, "Últimos 30 dias | " + periodo, "Volume e desempenho",
                "Registros: " + recentes.size() + " | Conclusões: " + concluidas30.size() + "\nConclusões dentro do prazo: " + taxa
                + " | Sem prazo avaliável: " + (concluidas30.size()-avaliaveis)
                + "\nTempo médio até conclusão: " + (media.isPresent() ? String.format(Locale.forLanguageTag("pt-BR"), "%.1f dias", media.getAsDouble()) : "Não disponível")
                + "\nArquivadas não são consideradas soluções. Indicadores refletem os documentos ainda disponíveis no banco."));
        ranking(linhas, secao, "Registros por categoria — 30 dias", recentes, categoria);
        ranking(linhas, secao, "Registros por bairro — 30 dias", recentes, o -> o.getLocalizacao() == null ? "Não informado" : valor(o.getLocalizacao().getBairro()));
        ranking(linhas, secao, "Criticidade atual dos registros — 30 dias", recentes, o -> valor(o.getGrauCriticidade()));
        return new DadosRelatorioAutomatico(ontem, agora, amanha, novas.size(), abertas.size(), criticas.size(), vencidas,
                concluidas.size(), noPrazo, atrasadas, semPrazo, arquivadas.size(), exclusoes.size(), List.copyOf(linhas));
    }

    private List<Ocorrencia> finalizadas(StatusOcorrencia status, Instant inicio, Instant fim) {
        return ocorrencias.buscarOcorrenciasFinalizadasNoPeriodo(status, inicio, fim).stream()
                .filter(o -> o.getStatusOcorrencia() == status)
                .filter(o -> { Instant d = dataFinalizacao(o); return d != null && !d.isBefore(inicio) && d.isBefore(fim); })
                .sorted(Comparator.comparing(MontarRelatorioAutomaticoUseCase::dataFinalizacao)).toList();
    }

    // Estados finais são irreversíveis; o primeiro registro com o status final marca a transição.
    private static Instant dataFinalizacao(Ocorrencia o) {
        if (o.getStatusOcorrencia() != StatusOcorrencia.CONCLUIDO && o.getStatusOcorrencia() != StatusOcorrencia.ARQUIVADO) return null;
        if (o.getHistoricoOcorrencias() == null) return null;
        return o.getHistoricoOcorrencias().stream().filter(Objects::nonNull)
                .filter(h -> h.getStatus() == o.getStatusOcorrencia()).map(HistoricoOcorrencia::getDataEnvio)
                .filter(Objects::nonNull).min(Comparator.naturalOrder()).orElse(null);
    }
    private static Instant ultimaAtualizacao(Ocorrencia o) {
        if (o.getHistoricoOcorrencias() == null) return o.getDataOcorrencia();
        return o.getHistoricoOcorrencias().stream().filter(Objects::nonNull).map(HistoricoOcorrencia::getDataEnvio)
                .filter(Objects::nonNull).max(Comparator.naturalOrder()).orElse(o.getDataOcorrencia());
    }
    private static String prazo(Ocorrencia o) {
        if (o.getStatusOcorrencia() != StatusOcorrencia.CONCLUIDO) return "Não se aplica";
        Instant d = dataFinalizacao(o);
        if (d == null || o.getDataEstimadaSolucao() == null) return "Prazo não informado";
        return d.isAfter(o.getDataEstimadaSolucao()) ? "Fora do prazo" : "Dentro do prazo";
    }
    private static String endereco(Ocorrencia o) {
        var l = o.getLocalizacao();
        if (l == null) return "Não informado";
        return valor(l.getLogradouro()) + " | " + valor(l.getBairro()) + " | " + valor(l.getCidade()) + " - " + valor(l.getEstado())
                + " | Coord.: " + valor(l.getLatitude()) + ", " + valor(l.getLongitude());
    }
    private static String data(Instant d) { return d == null ? "Não informado" : HORA.format(d); }
    private static String valor(Object v) { return v == null || v.toString().isBlank() ? "Não informado" : v.toString(); }
    private static void vazio(List<Linha> linhas, String secao, boolean vazio, String mensagem) {
        if (vazio) linhas.add(new Linha(secao, "Sem registros", "Nenhum registro", mensagem));
    }
    private static void ranking(List<Linha> linhas, String secao, String grupo, List<Ocorrencia> lista, Function<Ocorrencia,String> chave) {
        Map<String,Long> contagem = lista.stream().collect(Collectors.groupingBy(chave, Collectors.counting()));
        if (contagem.isEmpty()) { linhas.add(new Linha(secao, grupo, "Sem registros", "Nenhum registro no período.")); return; }
        contagem.entrySet().stream().sorted(Map.Entry.<String,Long>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()))
                .forEach(e -> linhas.add(new Linha(secao, grupo, e.getKey(), e.getValue() + " registro(s) | "
                        + String.format(Locale.forLanguageTag("pt-BR"), "%.1f%%", 100.0*e.getValue()/lista.size()))));
    }
}
