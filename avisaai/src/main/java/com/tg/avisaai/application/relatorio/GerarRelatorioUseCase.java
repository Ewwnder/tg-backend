package com.tg.avisaai.application.relatorio;

import org.springframework.stereotype.Service;

import com.tg.avisaai.application.relatorio.MontarRelatorioPDFUseCase;
import com.tg.avisaai.application.relatorio.MontarDadosRelatorioUseCase;
import com.tg.avisaai.infrastructure.security.SecurityUtils;

import java.time.ZoneId;
import java.time.LocalDate;
import java.util.List;

import com.tg.avisaai.infrastructure.mail.MailSenderImplementation;
import com.tg.avisaai.model.Relatorio.DadosRelatorio;
import com.tg.avisaai.model.Usuario.Usuario;
import com.tg.avisaai.model.Usuario.UsuarioRepository;
import com.tg.avisaai.presentation.dto.relatorio.RelatorioManualRequest;

@Service 
public class GerarRelatorioUseCase {

    private final MontarDadosRelatorioUseCase montarDadosRelatorioUseCase;
    private final MontarRelatorioPDFUseCase montarRelatorioPDFUseCase;
    private static final ZoneId ZONE = ZoneId.of("America/Sao_Paulo");
    private final MailSenderImplementation mailSender;
    private final UsuarioRepository usuarioRepository;

    public GerarRelatorioUseCase(MontarDadosRelatorioUseCase montarDadosRelatorioUseCase, 
        MailSenderImplementation mailSender, MontarRelatorioPDFUseCase montarRelatorioPDFUseCase, UsuarioRepository usuarioRepository){
        this.montarDadosRelatorioUseCase = montarDadosRelatorioUseCase;
        this.montarRelatorioPDFUseCase = montarRelatorioPDFUseCase;
        this.mailSender = mailSender;
        this.usuarioRepository = usuarioRepository;
    }

    public void gerarManual(RelatorioManualRequest request){
      
        DadosRelatorio dados = montarDadosRelatorioUseCase.executar(
            request.dataInicial(),
            request.dataFinal(),
            request.bairros(),
            request.status(),
            request.grausCriticidade(),
            request.bairros() != null && !request.bairros().isEmpty()
        );

        Usuario admin = usuarioRepository.buscarPeloId(SecurityUtils.getUsuarioIdLogado());

        byte[] pdf = montarRelatorioPDFUseCase.executar(dados);
        mailSender.enviarRelatorioPDFEmail(admin.getEmail().getValue(), "MANUAL", "Segue em anexo o relatório de ocorrências do AvisaAí.", pdf);
    
    }

    public void gerarAutomatico(){
        LocalDate hoje = LocalDate.now(ZONE);
        LocalDate ontem = hoje.minusDays(1);
        DadosRelatorio montarDados = montarDadosRelatorioUseCase.executar(
            ontem,
            ontem,
            List.of(),
            List.of(),
            List.of(),
            true
     );
    }
}
