package com.tg.avisaai.infrastructure.notifications;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import lombok.Getter;
import lombok.Setter;

@Configuration 
@ConfigurationProperties (prefix="firebase")
@Getter 
@Setter 
public class FireBaseProperties {

  private Resource serviceAccount;

  public FireBaseProperties(){}

  public FireBaseProperties(Resource serviceAccount){
        this.serviceAccount = serviceAccount;
  }
}

