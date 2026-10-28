package com.tg.avisaai.application.notificacao;

import java.util.List;

import org.springframework.stereotype.Service;

import com.tg.avisaai.model.Notificacoes.Notificacao;
import com.tg.avisaai.model.Notificacoes.NotificacaoRepository;

@Service 
public class RegistrarNotificacaoUseCase {

    private final NotificacaoRepository repository;

    public RegistrarNotificacaoUseCase(NotificacaoRepository repository){
        this.repository = repository;
    }


    public void executar(String mensagem, String tipoNotificacao, String novoStatus, String ocorrenciaId, String usuarioId){
        Notificacao notificacao = new Notificacao(usuarioId, ocorrenciaId, tipoNotificacao, novoStatus, mensagem);
        repository.salvar(notificacao);
    }

    public void executarVarias(List<Notificacao> notificacoes){
        repository.salvarVarias(notificacoes);
    }

}
