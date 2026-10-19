package com.tg.avisaai.presentation.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tg.avisaai.infrastructure.notifications.FireBaseSenderImplementation;

@RestController 
@RequestMapping ("/test/notificacoes")
public class NotificaçõesController {


    private final FireBaseSenderImplementation fireBaseSender;

    public NotificaçõesController(FireBaseSenderImplementation fireBaseSender){
        this.fireBaseSender = fireBaseSender;
    }

    @PostMapping("/testar-inscricao")
    public ResponseEntity<String> testarInscricao() {
        fireBaseSender.inscreverEmOcorrencia("token-falso-para-teste-123456", "ocorrencia-999");
        return ResponseEntity.ok("Código executado! Verifique os logs.");
    }

}
//