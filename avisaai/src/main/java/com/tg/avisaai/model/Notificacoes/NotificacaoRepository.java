package com.tg.avisaai.model.Notificacoes;


import org.springdoc.core.converters.models.Pageable;
import org.springframework.data.domain.Page;

public interface NotificacaoRepository {

    void salvar(Notificacao notificacao);
    Notificacao buscarPorId(String id);
    Page<Notificacao> buscarTodas(Pageable pageable);
    Page<Notificacao> buscarPorUsuarioId(String userId, Pageable pageable);
    Page<Notificacao> buscarPorUsuarioENaoLidas(String userId, boolean lida, Pageable pageable); 
}
