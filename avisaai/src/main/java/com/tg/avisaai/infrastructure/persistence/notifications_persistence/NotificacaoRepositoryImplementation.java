package com.tg.avisaai.infrastructure.persistence.notifications_persistence;


import java.util.List;

import org.springdoc.core.converters.models.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import com.tg.avisaai.application.exceptions.NotFoundException;
import com.tg.avisaai.model.Notificacoes.Notificacao;
import com.tg.avisaai.model.Notificacoes.NotificacaoRepository;

@Repository 
public class NotificacaoRepositoryImplementation implements NotificacaoRepository{

    private final NotificacaoRepositoryMongo mongo;
    private final MongoTemplate mongoTemplate;

    public NotificacaoRepositoryImplementation(NotificacaoRepositoryMongo mongo, MongoTemplate mongoTemplate){
        this.mongo = mongo;
        this.mongoTemplate  = mongoTemplate;
    }


    @Override
    public void salvar(Notificacao notificacao) {
        mongo.save(notificacao);
    }

    @Override
    public Notificacao buscarPorId(String id) {
        return mongo.findById(id)
            .orElseThrow(() -> new NotFoundException("Notificação com id: " + id + " não encontrada"));
    }

    @Override
    public Page<Notificacao> buscarTodas(Pageable pageable) {
        return mongo.findAll(pageable);
    }

    @Override
    public Page<Notificacao> buscarPorUsuarioId(String userId, Pageable pageable) {
        return mongo.findByUsuarioId(userId, pageable);
    }

    @Override
    public Page<Notificacao> buscarPorUsuarioENaoLidas(String userId, boolean lida, Pageable pageable) {
        return mongo.findByUsuarioIdAndLida(userId, false, pageable);
    }


    @Override
    public void salvarVarias(List<Notificacao> notificacoes) {
        mongo.saveAll(notificacoes);
    }   

}
