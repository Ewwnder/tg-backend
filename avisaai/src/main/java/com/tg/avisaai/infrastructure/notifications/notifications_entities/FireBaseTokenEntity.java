package com.tg.avisaai.infrastructure.notifications.notifications_entities;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.tg.avisaai.model.valueobjects.Email;

import lombok.Getter;
import lombok.Setter;

@Document 
@Getter 
@Setter 
public class FireBaseTokenEntity {

    @Id 
    private String id;
    private String userId;
    private Email email;
    private Set<DeviceToken> fcmTokens;


    public FireBaseTokenEntity(){}

    public FireBaseTokenEntity(String userId, String email, String fcmToken){
        this.userId = userId;
        this.email = new Email(email);
        this.fcmTokens = new HashSet<>();
        this.fcmTokens.add(new DeviceToken(fcmToken));
    }

    public void adicionarToken(String fcmToken){

        this.fcmTokens.add(new DeviceToken(fcmToken));

    }
}
