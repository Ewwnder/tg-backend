package com.tg.avisaai.presentation.controllers;

import com.tg.avisaai.infrastructure.notifications.MailSenderImplementation;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tg.avisaai.application.shared.ValidarCodigoService;
import com.tg.avisaai.model.Usuario.CodigoVerificacao;
import com.tg.avisaai.presentation.dto.usuario.ValidarCodigoReenvioRequest;
import com.tg.avisaai.presentation.dto.usuario.ValidarCodigoRequest;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("codigo")
public class ValidarControlller {


    private final MailSenderImplementation mailSenderImplementation;
    private final ValidarCodigoService validarCodigoService;

    public ValidarControlller(ValidarCodigoService validarCodigoService, MailSenderImplementation mailSenderImplementation){
        this.validarCodigoService = validarCodigoService;
        this.mailSenderImplementation = mailSenderImplementation;
    }

   @PostMapping("validar")
    public ResponseEntity<String> validarCodigo(@Valid @RequestBody ValidarCodigoRequest validarCodigoRequest) { 
        Boolean estaValidado = validarCodigoService.validarCodigo(validarCodigoRequest.email(), validarCodigoRequest.codigo());
        return estaValidado? 
            ResponseEntity.ok("[OK] Código validado") : 
            ResponseEntity.badRequest().body("[ERRO] Não foi possível validar o código, tente novamente");
    }
    @PostMapping("/reenviar-codigo")
    public ResponseEntity <String> reenviarCodigo(@RequestBody @Valid ValidarCodigoReenvioRequest validarCodigoReenvioRequest) {
        
        validarCodigoService.gerarCodigoVerificacao(validarCodigoReenvioRequest.email());
        return ResponseEntity.ok("Um novo código foi reenviado no e-mail informado");
    }
    
    
}
