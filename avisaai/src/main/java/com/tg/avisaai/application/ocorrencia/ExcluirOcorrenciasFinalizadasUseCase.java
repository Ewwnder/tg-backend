package com.tg.avisaai.application.ocorrencia;

import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.tg.avisaai.application.shared.ExcluirFotoS3Service;
import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.model.Ocorrencia.historico.AgrupamentoHistorico;
import com.tg.avisaai.model.Ocorrencia.historico.HistoricoEstatisticoRepository;

@Service
public class ExcluirOcorrenciasFinalizadasUseCase {

    private static final Logger log =
        LoggerFactory.getLogger(
            ExcluirOcorrenciasFinalizadasUseCase.class
        );

    private static final ZoneId ZONA =
        ZoneId.of("America/Sao_Paulo");

    private final HistoricoEstatisticoRepository
        exclusaoRepository;

    private final ExcluirFotoS3Service
        excluirFotoS3Service;

    @Value("${avisaai.exclusao.retencao-minutos}")
    private long retencaoMinutos;

    public ExcluirOcorrenciasFinalizadasUseCase(

        HistoricoEstatisticoRepository exclusaoRepository,

        ExcluirFotoS3Service excluirFotoS3Service

    ) {

        this.exclusaoRepository = exclusaoRepository;

        this.excluirFotoS3Service = excluirFotoS3Service;
    }

    // EXECUTAR ROTINA DE EXCLUSÃO

    public void executar() {

        if (retencaoMinutos <= 0) {

            throw new IllegalStateException(
                "O tempo de retenção deve ser positivo."
            );
        }

        Instant agora = Instant.now();

        Instant limite = agora.minus(
            retencaoMinutos,
            ChronoUnit.MINUTES
        );

        String periodo = YearMonth.from(
            agora.atZone(ZONA)
        ).toString();

        log.info(
            "========================================"
        );

        log.info(
            "INICIANDO EXCLUSÃO DE OCORRÊNCIAS"
        );

        log.info(
            "Data de execução: {}",
            agora.atZone(ZONA)
        );

        log.info(
            "Limite de retenção: {}",
            limite.atZone(ZONA)
        );

        // BUSCAR OCORRÊNCIAS ELEGÍVEIS

        List<Ocorrencia> ocorrencias =
            exclusaoRepository.buscarFinalizadasAntesDe(
                limite
            );

        log.info(
            "Ocorrências encontradas: {}",
            ocorrencias.size()
        );

        long excluidas = 0;
        long ignoradas = 0;
        long falhas = 0;

        // PROCESSAR CADA OCORRÊNCIA

        for (Ocorrencia ocorrencia : ocorrencias) {

            try {

                boolean excluida = processarOcorrencia(
                    ocorrencia,
                    limite,
                    periodo
                );

                if (excluida) {

                    excluidas++;

                    log.info(
                        "Ocorrência excluída: {}",
                        ocorrencia.getId()
                    );

                } else {

                    ignoradas++;
                }

            } catch (Exception e) {

                falhas++;

                log.error(
                    "Erro ao excluir ocorrência {}",
                    ocorrencia.getId(),
                    e
                );
            }
        }

        // RESUMO DA EXECUÇÃO

        log.info(
            "========================================"
        );

        log.info(
            "EXCLUSÃO FINALIZADA"
        );

        log.info(
            "Encontradas: {}",
            ocorrencias.size()
        );

        log.info(
            "Excluídas: {}",
            excluidas
        );

        log.info(
            "Ignoradas: {}",
            ignoradas
        );

        log.info(
            "Falhas: {}",
            falhas
        );

        log.info(
            "Período histórico: {}",
            periodo
        );

        log.info(
            "========================================"
        );
    }

    // PROCESSAR UMA OCORRÊNCIA

    private boolean processarOcorrencia(

        Ocorrencia ocorrencia,

        Instant limite,

        String periodo

    ) {

        // 1. MONTAR AGRUPAMENTO ESTATÍSTICO

        AgrupamentoHistorico agrupamento =
            montarAgrupamento(ocorrencia);

        // 2. CONSOLIDAR HISTÓRICO

        boolean consolidado =
            exclusaoRepository.consolidarHistorico(

                ocorrencia.getId(),

                limite,

                periodo,

                agrupamento
            );

        if (!consolidado) {

            log.warn(
                "Ocorrência não está elegível para exclusão: {}",
                ocorrencia.getId()
            );

            return false;
        }

        // 3. EXCLUIR FOTOS DO S3

        excluirFotos(ocorrencia);

        // 4. EXCLUIR OCORRÊNCIA DO MONGODB

        return exclusaoRepository.excluirOcorrencia(
            ocorrencia.getId(),
            limite
        );
    }

    // MONTAR AGRUPAMENTO ESTATÍSTICO

    private AgrupamentoHistorico montarAgrupamento(
        Ocorrencia ocorrencia
    ) {

        String bairro = "Não informado";

        if (ocorrencia.getLocalizacao() != null &&
            ocorrencia.getLocalizacao().getBairro() != null &&
            !ocorrencia.getLocalizacao().getBairro().isBlank()) {

            bairro = ocorrencia
                .getLocalizacao()
                .getBairro();
        }

        String criticidade =
            ocorrencia.getGrauCriticidade() != null

                ? ocorrencia.getGrauCriticidade().name()

                : "NAO_INFORMADA";

        return new AgrupamentoHistorico(

            ocorrencia.getCategoriaId(),

            bairro,

            ocorrencia.getStatusOcorrencia().name(),

            criticidade,

            1L
        );
    }

    // EXCLUIR TODAS AS FOTOS DA OCORRÊNCIA

    private void excluirFotos(
        Ocorrencia ocorrencia
    ) {

        Set<String> fotos = new HashSet<>();

        // FOTO PRINCIPAL

        if (ocorrencia.getUrlFoto() != null &&
            !ocorrencia.getUrlFoto().isBlank()) {

            fotos.add(
                ocorrencia.getUrlFoto()
            );
        }

        // FOTOS PRESENTES NO HISTÓRICO

        if (ocorrencia.getHistoricoOcorrencias() != null) {

            ocorrencia.getHistoricoOcorrencias()
                .forEach(historico -> {

                    if (historico != null &&
                        historico.getUrlFoto() != null &&
                        !historico.getUrlFoto().isBlank()) {

                        fotos.add(
                            historico.getUrlFoto()
                        );
                    }
                });
        }

        // EXCLUIR TODAS AS FOTOS IDENTIFICADAS

        for (String urlFoto : fotos) {

            excluirFotoS3Service.excluir(
                urlFoto
            );
        }
    }
}