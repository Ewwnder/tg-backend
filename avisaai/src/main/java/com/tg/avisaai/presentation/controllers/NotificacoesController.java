package com.tg.avisaai.presentation.controllers;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tg.avisaai.application.notificacao.ListarNotificacoesUseCase;
import com.tg.avisaai.application.notificacao.MarcarNotificacaoComoLidaUseCase;
import com.tg.avisaai.infrastructure.notifications.FireBaseSenderImplementation;
import com.tg.avisaai.model.Notificacoes.Notificacao;
import com.tg.avisaai.presentation.dto.notificacao.NotificacaoResponse;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;


@RestController 
@RequestMapping ("notificacoes")
public class NotificacoesController {


    private final ListarNotificacoesUseCase listarNotificacoesUseCase;
    private final MarcarNotificacaoComoLidaUseCase marcarNotificacaoComoLidaUseCase;

    public NotificacoesController(ListarNotificacoesUseCase listarNotificacoesUseCase,
        MarcarNotificacaoComoLidaUseCase marcarNotificacaoComoLidaUseCase
    ){
        this.listarNotificacoesUseCase = listarNotificacoesUseCase;
        this.marcarNotificacaoComoLidaUseCase = marcarNotificacaoComoLidaUseCase;
    }

    @GetMapping 
    public ResponseEntity<Page<NotificacaoResponse>> listarNotificacoes(
        @PageableDefault(page = 0, size = 20, sort = "dataNotificacao", direction = Direction.DESC) Pageable pageable) {
      
        return ResponseEntity.ok(listarNotificacoesUseCase.executar(pageable));
    }

    @PutMapping("{id}")
    public ResponseEntity<Void> marcarComoLida(@PathVariable String id) {
        
        marcarNotificacaoComoLidaUseCase.executar(id);
        
        return ResponseEntity.noContent().build();
    }


}
//