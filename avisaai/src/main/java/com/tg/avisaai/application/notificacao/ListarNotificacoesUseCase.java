package com.tg.avisaai.application.notificacao;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import com.tg.avisaai.infrastructure.security.SecurityUtils;
import com.tg.avisaai.model.Notificacoes.Notificacao;
import com.tg.avisaai.model.Notificacoes.NotificacaoRepository;
import com.tg.avisaai.presentation.dto.notificacao.NotificacaoResponse;

@Service 
public class ListarNotificacoesUseCase {

    private final NotificacaoRepository repository;

    public ListarNotificacoesUseCase(NotificacaoRepository repository){
        this.repository = repository;
    }
    public Page<NotificacaoResponse> executar(Pageable pageable){
        Page<Notificacao> notificacaoes = repository.buscarPorUsuarioENaoLidas(SecurityUtils.getUsuarioIdLogado(), false, pageable);
        return notificacaoes.map(n -> converterParaDTO(n));
    }

    public NotificacaoResponse converterParaDTO(Notificacao notificacao){
        return new NotificacaoResponse(notificacao.getId(), notificacao.getOcorrenciaId(), notificacao.getTipoNotificacao(), notificacao.getMensagem(), notificacao.isLida(), notificacao.getDataNotificacao());
    }
}
