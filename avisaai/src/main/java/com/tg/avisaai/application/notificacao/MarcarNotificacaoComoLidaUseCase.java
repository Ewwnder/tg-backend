package com.tg.avisaai.application.notificacao;

import org.springframework.stereotype.Service;

import com.tg.avisaai.model.Notificacoes.Notificacao;
import com.tg.avisaai.model.Notificacoes.NotificacaoRepository;

@Service 
public class MarcarNotificacaoComoLidaUseCase {


    private final NotificacaoRepository repository;

    public MarcarNotificacaoComoLidaUseCase(NotificacaoRepository repository){
        this.repository = repository;
    }

    public void executar(String id){
        Notificacao notificacao = repository.buscarPorId(id);
        notificacao.setLida(true);
        repository.salvar(notificacao);
    }

}
