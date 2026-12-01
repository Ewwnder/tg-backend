package com.tg.avisaai.infrastructure.mail;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import com.tg.avisaai.application.exceptions.EmailSendingException;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class MailSenderImplementation {

    private final JavaMailSender emailSender;

    @Value("${spring.mail.username}")
    private String username;
   
    private SpringTemplateEngine templateEngine;

    public MailSenderImplementation(JavaMailSender emailSender, SpringTemplateEngine templateEngine) {
        this.emailSender = emailSender;
        this.templateEngine = templateEngine;
    } 

   @Async
   public void enviarCodigoVerificacao(String destinatario, String nomeUsuario, String codigo) {
        Context context = new Context();
        context.setVariable("nome", nomeUsuario);
        context.setVariable("codigo", codigo);

        String htmlContent = templateEngine.process("email-verificacao", context);

        MimeMessage message = emailSender.createMimeMessage();
        try{

        
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(username);
        helper.setTo(destinatario);
        helper.setSubject("Seu código de verificação");
        helper.setText(htmlContent, true); // 'true' habilita renderização HTML

        emailSender.send(message);
        }catch(MessagingException e){
            throw new EmailSendingException("Não foi possível enviar o e-mail com o código de verificação, tente novamente. Caso o erro persista contate algum administrador do sistema. Erro informado: " + e.getMessage());
        }
    }

    @Async
    public void enviarLinkRedefinirSenha(String destinatario, String nomeUsuario, String token) {
        Context context = new Context();
          String link = "https://www.avisaai.duckdns.org/redefinir-senha?token="
            + URLEncoder.encode(token, StandardCharsets.UTF_8);
        context.setVariable("nome", nomeUsuario);
      
        context.setVariable("link", link);

        String htmlContent = templateEngine.process("email-esqueci-a-senha", context);

        MimeMessage message = emailSender.createMimeMessage();
        try{

        
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(username);
        helper.setTo(destinatario);
        helper.setSubject("Redefinição de senha");
        helper.setText(htmlContent, true);
        emailSender.send(message);
        }catch(MessagingException e){
            throw new EmailSendingException("Não foi possível enviar o e-mail de redefinição de senha, tente novamente. Caso o erro persista contate algum administrador do sistem. Erro informado: " + e.getMessage());
        }
    }

    @Async
    public void enviarRelatorioPDFEmail(String destinatario, String assunto, String corpo, byte[] pdf){
        MimeMessage mensagem = emailSender.createMimeMessage();


        if (pdf == null || pdf.length == 0) {
            throw new IllegalArgumentException(
                    "Não é possível enviar o relatório: PDF vazio ou nulo."
            );
        }

        try{
            MimeMessageHelper helper = new MimeMessageHelper(mensagem, true, "UTF-8");

            helper.setFrom(username);
            helper.setTo(destinatario);
            helper.setSubject("Relatório de Ocorrências - " + assunto);
            helper.setText(corpo);

            helper.addAttachment(
                    "relatorio-avisaai.pdf",
                    new ByteArrayResource(pdf)
            );
            emailSender.send(mensagem);


    } catch(MessagingException e){
        System.out.println("Não foi possível enviar o e-mail com o relatório, tente novamente. Caso o erro persista contate algum administrador do sistem. Erro informado: " + e.getMessage());
    }
}


public void enviarRelatorioPDFAutomaticoEmail(String destinatario, String assunto,
        String corpo, byte[] pdf, String nomeArquivo) {
    if (pdf == null || pdf.length == 0) {
        throw new IllegalArgumentException("PDF vazio ou nulo.");
    }
    MimeMessage mensagem = emailSender.createMimeMessage();
    try {
        MimeMessageHelper helper = new MimeMessageHelper(mensagem, true, "UTF-8");
        helper.setFrom(username);
        helper.setTo(destinatario);
        helper.setSubject("Relatório de Ocorrências - " + assunto);
        helper.setText(corpo);
        helper.addAttachment(nomeArquivo, new ByteArrayResource(pdf), "application/pdf");
        emailSender.send(mensagem);
    } catch (MessagingException e) {
        throw new EmailSendingException("Falha no envio do relatório automático: " + e.getMessage());
    }
}

}
