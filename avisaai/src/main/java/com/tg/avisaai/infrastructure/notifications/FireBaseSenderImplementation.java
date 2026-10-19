package com.tg.avisaai.infrastructure.notifications;

import java.util.List;

import org.springframework.stereotype.Service;

import com.google.firebase.FirebaseApp;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.tg.avisaai.application.exceptions.ExternalResourceException;

@Service 
public class FireBaseSenderImplementation {

    private final FirebaseMessaging firebaseMessaging;

    public FireBaseSenderImplementation(FirebaseMessaging firebaseMessaging){
        this.firebaseMessaging = firebaseMessaging;
    }

    public void inscreverEmOcorrencia(String token, String ocorrenciaId){
        String nomeTopico = "ocorrencia-" + ocorrenciaId;
        try{
            firebaseMessaging.subscribeToTopic(List.of(token), nomeTopico);
        }catch (FirebaseMessagingException e) {
            throw new ExternalResourceException("Erro ao inscrever usuário no tópico do Firebase: "+ e);
         }

    }

    public void notificarAtualizacaoStatus(String ocorrenciaId, String novoStatus){
        String nomeTopico = "ocorrencia-"+ocorrenciaId;
        String ocorrenciaMascarada = ocorrenciaId.substring(0, 3) + ocorrenciaId.substring(ocorrenciaId.length()-3, ocorrenciaId.length());

        Message message = Message.builder()
                                .setTopic(nomeTopico)
                                .putData("title", "Atualização no status da sua ocorrência: " + ocorrenciaMascarada)
                                .putData("body", "O status da sua ocorrência mudou para: " + novoStatus)
                                .putData("ocorrenciaId", ocorrenciaId)
                                .build();

                                  try {
        firebaseMessaging.send(message);
        } catch (FirebaseMessagingException e) {
            throw new ExternalResourceException("Erro ao enviar notificação FCM: " + e.getMessage());
        }

    }


}
