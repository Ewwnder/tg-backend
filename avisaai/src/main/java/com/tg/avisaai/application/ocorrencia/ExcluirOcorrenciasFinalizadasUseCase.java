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
import org.springframework.stereotype.Service;

import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaRepository;
import com.tg.avisaai.model.Ocorrencia.historico.AgrupamentoHistorico;
import com.tg.avisaai.model.Ocorrencia.historico.HistoricoEstatisticoRepository;
import com.tg.avisaai.infrastructure..ExcluirFotoS3Service;

@Service
public class ExcluirOcorrenciasFinalizadasUseCase {

    private static final Logger log =
        LoggerFactory.getLogger(
            ExcluirOcorrenciasFinalizadasUseCase.class
        );

    private static final ZoneId ZONA =
        ZoneId.of("America/Sao_Paulo");

    private static final long TEMPO_RETENCAO_MINUTOS = 10;

    private final OcorrenciaRepository ocorrenciaRepository;

    private final HistoricoEstatisticoRepository
        historicoRepository;

    private final AmazonS3FileStorage excluirFotoS3Service;

    public ExcluirOcorrenciasFinalizadasUseCase(
        OcorrenciaRepository ocorrenciaRepository,
        HistoricoEstatisticoRepository historicoRepository,
        ExcluirFotoS3Service excluirFotoS3Service
    ) {
        this.ocorrenciaRepository = ocorrenciaRepository;
        this.historicoRepository = historicoRepository;
        this.excluirFotoS3Service = excluirFotoS3Service;
    }

    public void executar() {

        Instant agora = Instant.now();

        Instant limite = agora.minus(
            TEMPO_RETENCAO_MINUTOS,
            ChronoUnit.MINUTES
        );

        String periodo = YearMonth.from(
            agora.atZone(ZONA)
        ).toString();

        List<Ocorrencia> ocorrencias =
            ocorrenciaRepository.buscarFinalizadasAntesDe(
                limite
            );

        long excluidas = 0;
        long falhas = 0;
        long ignoradas = 0;

        log.info(
            "Iniciando exclusão de ocorrências. Limite: {}",
            limite.atZone(ZONA)
        );

        log.info(
            "Ocorrências encontradas: {}",
            ocorrencias.size()
        );

        for (Ocorrencia ocorrencia : ocorrencias) {

            try {

                // CONSOLIDAR HISTÓRICO

                if (!ocorrencia.isHistoricoConsolidado()) {

                    AgrupamentoHistorico agrupamento =
                        montarAgrupamento(ocorrencia);

                    boolean consolidado =
                        historicoRepository.consolidar(
                            ocorrencia.getId(),
                            periodo,
                            agrupamento
                        );

                    if (!consolidado) {

                        ignoradas++;
                        continue;
                    }

                    log.info(
                        "Histórico consolidado: {}",
                        ocorrencia.getId()
                    );
                }

                // EXCLUIR TODAS AS FOTOS DO S3

                excluirFotos(ocorrencia);

                // EXCLUIR OCORRÊNCIA DO MONGODB

                boolean excluida =
                    ocorrenciaRepository
                        .excluirFinalizadaConsolidada(
                            ocorrencia.getId(),
                            limite
                        );

                if (excluida) {

                    excluidas++;

                    log.info(
                        "Ocorrência excluída: {}",
                        ocorrencia.getId()
                    );

                } else {

                    ignoradas++;

                    log.warn(
                        "Ocorrência não excluída: {}",
                        ocorrencia.getId()
                    );
                }

            } catch (Exception e) {

                falhas++;

                log.error(
                    "Erro ao processar ocorrência {}",
                    ocorrencia.getId(),
                    e
                );
            }
        }

        log.info(
            """
            ========================================
            EXCLUSÃO DE OCORRÊNCIAS FINALIZADA
            ========================================
            Encontradas: {}
            Excluídas: {}
            Ignoradas: {}
            Falhas: {}
            Período histórico: {}
            ========================================
            """,
            ocorrencias.size(),
            excluidas,
            ignoradas,
            falhas,
            periodo
        );
    }

    private AgrupamentoHistorico montarAgrupamento(
        Ocorrencia ocorrencia
    ) {

        String bairro =
            ocorrencia.getLocalizacao() != null
                ? ocorrencia.getLocalizacao().getBairro()
                : null;

        if (bairro == null || bairro.isBlank()) {
            bairro = "Não informado";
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

    private void excluirFotos(Ocorrencia ocorrencia) {

        Set<String> fotos = new HashSet<>();

        // FOTO PRINCIPAL

        if (ocorrencia.getUrlFoto() != null &&
            !ocorrencia.getUrlFoto().isBlank()) {

            fotos.add(ocorrencia.getUrlFoto());
        }

        // FOTOS DO HISTÓRICO DA OCORRÊNCIA

        if (ocorrencia.getHistoricoOcorrencias() != null) {

            ocorrencia.getHistoricoOcorrencias()
                .forEach(historico -> {

                    if (historico != null &&
                        historico.getUrlFoto() != null &&
                        !historico.getUrlFoto().isBlank()) {

                        fotos.add(historico.getUrlFoto());
                    }
                });
        }

        // EXCLUIR CADA FOTO

        for (String urlFoto : fotos) {

            excluirFotoS3Service.excluir(urlFoto);
        }
    }
}