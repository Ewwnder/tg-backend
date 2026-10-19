package com.tg.avisaai.infrastructure.persistence.notifications_persistence;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.tg.avisaai.infrastructure.notifications.notifications_entities.FireBaseTokenEntity;

public interface FireBaseTokenRepositoryMongo extends MongoRepository<FireBaseTokenEntity, String> {

    
} 
