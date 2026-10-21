package com.tg.avisaai.presentation.controllers;

import org.springframework.boot.web.server.autoconfigure.ServerProperties.Servlet;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tg.avisaai.infrastructure.notifications.FireBaseSenderImplementation;

import jakarta.servlet.ServletRequest;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@Controller 
@RequestMapping ("notificacoes")
public class NotificaçõesController {


    private final FireBaseSenderImplementation fireBaseSender;

    public NotificaçõesController(FireBaseSenderImplementation fireBaseSender){
        this.fireBaseSender = fireBaseSender;
    }

    @PostMapping
    public ResponseEntity<String> testarInscricao() {
        fireBaseSender.inscreverEmOcorrencia("token-falso-para-teste-123456", "ocorrencia-999");
        return ResponseEntity.ok("Código executado! Verifique os logs.");
    }

    @GetMapping("segredo")
    public String exibirSegredo(HttpServletRequest request, Model model) {
          String sessionId = request.getSession(true).getId();
    
    // Se por algum motivo o ID for nulo ou vazio, define um valor visível para você testar
    if (sessionId == null || sessionId.isEmpty()) {
        sessionId = "Sessao-Nao-Identificada";
    }

        model.addAttribute("nomeUsuario", request.getSession().getId());

        return "pagina-teste";
        
    }
    

}
//