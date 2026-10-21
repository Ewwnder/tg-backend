package com.tg.avisaai.infrastructure.notifications.notifications_entities;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Getter;
import lombok.Setter;

@Document 
@Getter 
@Setter 
public class FireBaseTokenEntity {

    @Id
    private String id;

    private String fcmToken;

    @Indexed(unique = true)

    private String userId;


    public FireBaseTokenEntity(){}

    public FireBaseTokenEntity(String fcmToken, String userId){
        this.fcmToken = fcmToken;
        this.userId = userId;
    }

}
