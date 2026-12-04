package com.tg.avisaai.application.relatorio;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.tg.avisaai.application.relatorio.MontarRelatorioPDFUseCase;
import com.tg.avisaai.application.relatorio.MontarDadosRelatorioUseCase;
import com.tg.avisaai.infrastructure.security.SecurityUtils;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.tg.avisaai.infrastructure.mail.MailSenderImplementation;
import com.tg.avisaai.infrastructure.scheduling.RelatorioAutomaticoScheduler;
import com.tg.avisaai.model.Relatorio.automatico.DadosRelatorioAutomatico;
import com.tg.avisaai.model.Relatorio.automatico.RelatorioAutomaticoPDFGerador;
import com.tg.avisaai.model.Relatorio.manual.ContextoRelatorioManual;
import com.tg.avisaai.model.Relatorio.manual.DadosRelatorio;
import com.tg.avisaai.model.Usuario.Usuario;
import com.tg.avisaai.model.Usuario.UsuarioRepository;
import com.tg.avisaai.presentation.dto.relatorio.RelatorioManualRequest;

@Service 
public class GerarRelatorioUseCase {

  

    private final MontarDadosRelatorioUseCase montarDadosRelatorioUseCase;
    private final MontarRelatorioAutomaticoUseCase montarRelatorioAutomaticoUseCase;
    private final MontarRelatorioPDFUseCase montarRelatorioPDFUseCase;
    private static final ZoneId ZONE = ZoneId.of("America/Sao_Paulo");
    private final MailSenderImplementation mailSender;
    private final UsuarioRepository usuarioRepository;
    private static final Logger LOG = LoggerFactory.getLogger(RelatorioAutomaticoScheduler.class);

    public GerarRelatorioUseCase(MontarDadosRelatorioUseCase montarDadosRelatorioUseCase, 
        MailSenderImplementation mailSender, MontarRelatorioPDFUseCase montarRelatorioPDFUseCase, 
        MontarRelatorioAutomaticoUseCase montarRelatorioAutomaticoUseCase,UsuarioRepository usuarioRepository){
        this.montarDadosRelatorioUseCase = montarDadosRelatorioUseCase;
        this.montarRelatorioPDFUseCase = montarRelatorioPDFUseCase;
        this.mailSender = mailSender;
        this.usuarioRepository = usuarioRepository;
        this.montarRelatorioAutomaticoUseCase = montarRelatorioAutomaticoUseCase;
    }
public void gerarManual(RelatorioManualRequest request) {

    Usuario admin = usuarioRepository.buscarPeloId(
        SecurityUtils.getUsuarioIdLogado()
    );

    ContextoRelatorioManual contexto =
        montarDadosRelatorioUseCase.executarComContexto(
            request.dataInicial(),
            request.dataFinal(),
            request.bairros(),
            request.status(),
            request.grausCriticidade(),

            true,

            admin.getNome() + " - " + admin.getEmail().getValue()
        );

    byte[] pdf = montarRelatorioPDFUseCase.executar(contexto);

    mailSender.enviarRelatorioPDFEmail(
        admin.getEmail().getValue(),
        "Relatório manual de ocorrências - AvisaAí",
        "Segue em anexo o relatório de ocorrências do AvisaAí, "
            + "gerado conforme o período e os filtros solicitados.",
        pdf
    );
}
    public void gerarAutomatico() {
        var admins = usuarioRepository.buscarTodosAdministradores();
        if (admins.isEmpty()) { LOG.info("Relatório automático: nenhum administrador cadastrado."); return; }
        DadosRelatorioAutomatico dados = montarRelatorioAutomaticoUseCase.executar();
        byte[] pdf = montarRelatorioPDFUseCase.executar(dados);
        String referencia = dados.dataReferencia().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        String assunto = "AUTOMÁTICO - " + referencia;
        String arquivo = "avisaai-relatorio-" + dados.dataReferencia() + ".pdf";
        Set<String> enviados = new HashSet<>();
        int falhas = 0;
        for (Usuario admin : admins) {
            try {
                if (admin.getEmail() == null || admin.getEmail().getValue() == null || admin.getEmail().getValue().isBlank()) {
                    LOG.warn("Administrador sem e-mail válido: {}", admin.getId()); falhas++; continue;
                }
                String email = admin.getEmail().getValue();
                String chave = email.trim().toLowerCase(Locale.ROOT);
                if (enviados.contains(chave)) continue;
                mailSender.enviarRelatorioPDFAutomaticoEmail(email, assunto,
                        "Olá, " + admin.getNome() + ".\n\nSegue o relatório automático do AvisaAí referente a " + referencia
                        + ". O documento contém novos registros, prazos críticos, finalizações e indicadores de gestão.\n\nEquipe AvisaAí", pdf, arquivo);
                enviados.add(chave);
            } catch (RuntimeException e) {
                falhas++;
                LOG.error("Falha no envio automático ao administrador {}", admin.getId(), e);
            }
        }
        LOG.info("Relatório automático de {}: {} envio(s) aceito(s) pelo SMTP, {} falha(s).", referencia, enviados.size(), falhas);
    }
}
