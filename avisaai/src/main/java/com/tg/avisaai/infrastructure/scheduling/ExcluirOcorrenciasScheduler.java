package com.tg.avisaai.infrastructure.scheduling;

import java.time.LocalDate;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.tg.avisaai.application.ocorrencia.ExcluirOcorrenciasFinalizadasUseCase;

@Component
public class ExcluirOcorrenciasScheduler {

    private static final ZoneId ZONA =
        ZoneId.of("America/Sao_Paulo");

    private final ExcluirOcorrenciasFinalizadasUseCase
        excluirOcorrenciasUseCase;

    @Value("${avisaai.exclusao.data-teste:}")
    private String dataTeste;

    public ExcluirOcorrenciasScheduler(

        ExcluirOcorrenciasFinalizadasUseCase
            excluirOcorrenciasUseCase

    ) {

        this.excluirOcorrenciasUseCase =
            excluirOcorrenciasUseCase;
    }

    @Scheduled(
        cron = "${avisaai.exclusao.cron:-}",
        zone = "America/Sao_Paulo"
    )
    public void executar() {

        // LIMITAR A EXECUÇÃO À DATA DE TESTE,
        // QUANDO CONFIGURADA

        if (!dataTeste.isBlank()) {

            LocalDate dataConfigurada =
                LocalDate.parse(dataTeste);

            if (!LocalDate.now(ZONA)
                .equals(dataConfigurada)) {

                return;
            }
        }

        excluirOcorrenciasUseCase.executar();
    }
}