package com.tg.avisaai.infrastructure.notifications;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class MailSenderImplementation {

    private final JavaMailSender emailSender;

   
    private SpringTemplateEngine templateEngine;

    public MailSenderImplementation(JavaMailSender emailSender, SpringTemplateEngine templateEngine) {
        this.emailSender = emailSender;
        this.templateEngine = templateEngine;
    } // Injeta o motor de templates do Thymeleaf

   @Async
   public void enviarCodigoVerificacao(String destinatario, String nomeUsuario, String codigo) throws MessagingException {
        // 1. Passa as variáveis para o contexto do Thymeleaf
        Context context = new Context();
        context.setVariable("nome", nomeUsuario);
        context.setVariable("codigo", codigo);

        // 2. Renderiza o HTML "email-verificacao.html"
        String htmlContent = templateEngine.process("email-verificacao", context);

        // 3. Monta e envia a mensagem em HTML
        MimeMessage message = emailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom("gea.fatec.itu@gmail.com");
        helper.setTo(destinatario);
        helper.setSubject("Seu código de verificação");
        helper.setText(htmlContent, true); // 'true' habilita renderização HTML

        emailSender.send(message);
    }
}
