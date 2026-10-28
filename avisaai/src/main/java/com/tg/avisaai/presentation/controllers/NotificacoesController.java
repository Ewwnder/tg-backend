package com.tg.avisaai.presentation.controllers;

import java.util.List;

import org.springdoc.core.converters.models.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tg.avisaai.application.notificacao.ListarNotificacoesUseCase;
import com.tg.avisaai.infrastructure.notifications.FireBaseSenderImplementation;
import com.tg.avisaai.model.Notificacoes.Notificacao;
import com.tg.avisaai.presentation.dto.notificacao.NotificacaoResponse;

@RestController 
@RequestMapping ("notificacoes")
public class NotificaçõesController {


    private final ListarNotificacoesUseCase listarNotificacoesUseCase;

    public NotificaçõesController(ListarNotificacoesUseCase listarNotificacoesUseCase){
        this.listarNotificacoesUseCase = listarNotificacoesUseCase;
    }

    @GetMapping 
    public ResponseEntity<Page<NotificacaoResponse>> listarNotificacoes(
        @PageableDefault(page = 0, size = 20, sort = "dataNotificacao", direction = Direction.DESC) Pageable pageable) {
      
        return ResponseEntity.ok(listarNotificacoesUseCase.executar(pageable));
    }

    public NotificacaoResponse converterParaDTO(Notificacao notificacao){
        return new NotificacaoResponse(notificacao.getOcorrenciaId(), notificacao.getTipoAlteracao(), notificacao.getMensagem(), notificacao.isLida(), notificacao.getDataNotificacao());
    }

}
//