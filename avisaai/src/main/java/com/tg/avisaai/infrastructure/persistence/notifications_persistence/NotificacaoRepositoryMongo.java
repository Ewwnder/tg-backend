package com.tg.avisaai.infrastructure.persistence.notifications_persistence;

import java.util.Optional;

import org.springdoc.core.converters.models.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Component;

import com.tg.avisaai.model.Notificacoes.Notificacao;
import java.util.List;


@Component 
public interface NotificacaoRepositoryMongo extends MongoRepository<Notificacao, String>{


    Optional<Notificacao> findById(String id);
    Page<Notificacao> findByUsuarioId(String usuarioId, Pageable pageable);

    Page<Notificacao> findAll(Pageable pageable);

    Page<Notificacao> findByUsuarioIdAndLida(String userId, boolean lida, Pageable pageable);
    
} 
