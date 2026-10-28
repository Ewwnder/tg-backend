package com.tg.avisaai.infrastructure.notifications.notifications_entities;

import java.time.Instant;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class DeviceToken {

    private String token;
    private Instant ultimaAtualizacao;


    public DeviceToken(){}
    public DeviceToken(String token){
        this.token = token;
        this.ultimaAtualizacao = Instant.now();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DeviceToken that = (DeviceToken) o;
        return java.util.Objects.equals(token, that.token);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(token);
    }

}
