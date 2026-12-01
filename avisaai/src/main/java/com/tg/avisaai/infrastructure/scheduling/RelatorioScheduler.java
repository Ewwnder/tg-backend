package com.tg.avisaai.infrastructure.scheduling;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.tg.avisaai.application.relatorio.GerarRelatorioUseCase;

@Component
public class RelatorioScheduler {

     private final GerarRelatorioUseCase gerarRelatorioUseCase;

    public RelatorioScheduler(
            GerarRelatorioUseCase gerarRelatorioUseCase) {
        this.gerarRelatorioUseCase = gerarRelatorioUseCase;
    }

    @Scheduled(cron = "0 0 3 * * *", zone = "America/Sao_Paulo")
    public void gerarRelatoriosDiarios() {
        gerarRelatorioUseCase.gerarAutomatico();
}
}