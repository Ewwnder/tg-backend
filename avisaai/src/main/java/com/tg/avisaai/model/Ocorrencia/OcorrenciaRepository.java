package com.tg.avisaai.model.Ocorrencia;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OcorrenciaRepository {

    void salvar(Ocorrencia ocorrencia);
    List<Ocorrencia> buscarPorLocalizacaoProxima(String latitude, String longitude, double raio);
    Page<Ocorrencia> buscarTodasOcorrencias(String status, String categoria, Boolean feitosPorMim, Pageable pageable);
    Ocorrencia buscarPorId(String id);
    List<Ocorrencia> buscarPorLocalizacaoProximaSugestao(Double latitude, Double longitude, String categoriaId, double raioMetros);
    List<Ocorrencia> buscarParaRelatorio(Instant dataInicial, Instant dataFinal, List<String> bairros, List<StatusOcorrencia> status, List<GrauCriticidade> grausCriticidade);
    boolean existePelaCategoriaEStatusOcorrencia(String categoriaId, List<StatusOcorrencia> statusOcorrencias);
    List<Ocorrencia> buscarOcorrenciasRegistradasNoPeriodo(Instant dataInicial,Instant dataFinal);
    List<Ocorrencia> buscarOcorrenciasCriticas(Instant dataAtual,Instant limite);
    List<Ocorrencia> buscarOcorrenciasFinalizadasNoPeriodo(StatusOcorrencia status,Instant dataInicial,Instant dataFinal);
    List<Ocorrencia> buscarOcorrenciasParaExcluirNoDia(Instant limiteRetencao);
    List<Ocorrencia> buscarFinalizadasAntesDe(Instant limite);
    boolean excluirFinalizadaConsolidada(String id,Instant limite);
}
    