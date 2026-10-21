package com.tg.avisaai.application.ocorrencia;

import java.io.ObjectInputFilter.Status;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.google.firebase.messaging.Notification;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.tg.avisaai.application.exceptions.BusinessException;
import com.tg.avisaai.application.exceptions.DomainException;
import com.tg.avisaai.application.exceptions.ExternalResourceException;
import com.tg.avisaai.infrastructure.notifications.FireBaseSenderImplementation;
import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaRepository;
import com.tg.avisaai.model.Ocorrencia.StatusOcorrencia;

@Service 
public class AtualizarStatusOcorrenciaUseCase {

    private final OcorrenciaRepository ocorrenciaRepository;
    private final FireBaseSenderImplementation fireBaseSenderImplementation;

    public AtualizarStatusOcorrenciaUseCase(OcorrenciaRepository ocorrenciaRepository,
        FireBaseSenderImplementation fireBaseSenderImplementation
    ){
        this.ocorrenciaRepository = ocorrenciaRepository;
        this.fireBaseSenderImplementation = fireBaseSenderImplementation;
    }

    @Async
public void notificarAtualizacaoStatus(String ocorrenciaId, String novoStatus) {
    String nomeTopico = "ocorrencia-" + ocorrenciaId;

    String ocorrenciaMascarada =
        ocorrenciaId.substring(0, 3) + "..." +
        ocorrenciaId.substring(ocorrenciaId.length() - 3);

    Message message = Message.builder()
        .setTopic(nomeTopico)
        .setNotification(
            Notification.builder()
                .setTitle("Atualização na ocorrência: " + ocorrenciaMascarada)
                .setBody("O status da sua ocorrência mudou para: " + novoStatus)
                .build()
        )
        .putData("ocorrenciaId", ocorrenciaId)
        .build();

    try {
        String messageId = firebaseMessaging.send(message);

        System.out.println("Mensagem aceita pelo Firebase: " + messageId);
        System.out.println("Tópico utilizado: " + nomeTopico);

    } catch (FirebaseMessagingException e) {
        throw new ExternalResourceException(
            "Erro ao enviar notificação FCM: " + e.getMessage()
        );
    }
}

}
