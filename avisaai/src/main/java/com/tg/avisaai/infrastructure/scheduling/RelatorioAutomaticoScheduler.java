package com.tg.avisaai.infrastructure.scheduling;

import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.tg.avisaai.application.relatorio.GerarRelatorioUseCase;

@Component
public class RelatorioAutomaticoScheduler {
    private static final Logger LOG = LoggerFactory.getLogger(RelatorioAutomaticoScheduler.class);
    private final GerarRelatorioUseCase gerarRelatorioUseCase;

    public RelatorioAutomaticoScheduler(GerarRelatorioUseCase gerarRelatorioUseCase) {
        this.gerarRelatorioUseCase = gerarRelatorioUseCase;
    }

    @Scheduled(cron = "${avisaai.relatorio.automatico.cron:0 12 13 * * *}", zone = "America/Sao_Paulo")
    public void executar() {
        try { gerarRelatorioUseCase.gerarAutomatico(); }
        catch (RuntimeException e) { LOG.error("Falha na rotina diária do relatório automático", e); }
    }
}