package com.tg.avisaai.infrastructure.notifications;

import java.io.IOException;
import java.io.InputStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.FirebaseMessaging;
import com.tg.avisaai.application.exceptions.ExternalResourceException;

@Configuration 
public class FireBaseConfiguration {

    private FireBaseProperties fireBaseProperties; 

    public FireBaseConfiguration(FireBaseProperties fireBaseProperties){
        this.fireBaseProperties = fireBaseProperties;
    }


    @Bean 
    FirebaseMessaging firebaseMessaging(FirebaseApp firebaseApp) {
        return FirebaseMessaging.getInstance(firebaseApp);
    }

    @Bean
    FirebaseApp firebaseApp(GoogleCredentials credentials) {
        FirebaseOptions options = FirebaseOptions.builder()
        .setCredentials(credentials)
        .build();

        return FirebaseApp.initializeApp(options);
    }

    @Bean
    GoogleCredentials googleCredentials() throws IOException {
        if (fireBaseProperties.getServiceAccount() != null) {
            try (InputStream is = fireBaseProperties.getServiceAccount().getInputStream()) {
                return GoogleCredentials.fromStream(is);
            } catch(IOException e){
                throw new ExternalResourceException("Erro nas credenciais do Firebase");
            }
        } 
        else {
            // Use standard credentials chain. Useful when running inside GKE
            return GoogleCredentials.getApplicationDefault();
        }
    }


}
