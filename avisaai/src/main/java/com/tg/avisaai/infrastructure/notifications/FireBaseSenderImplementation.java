package com.tg.avisaai.infrastructure.notifications;

import java.util.ArrayList;
import java.util.List;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.google.firebase.FirebaseApp;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import com.google.firebase.messaging.TopicManagementResponse;
import com.tg.avisaai.application.exceptions.ExternalResourceException;
import com.tg.avisaai.application.exceptions.NotFoundException;
import com.tg.avisaai.application.notificacao.RegistrarNotificacaoUseCase;
import com.tg.avisaai.application.ocorrencia.BuscarInteressadosNaOcorrenciaUseCase;
import com.tg.avisaai.infrastructure.notifications.notifications_entities.FireBaseTokenEntity;
import com.tg.avisaai.infrastructure.persistence.notifications_persistence.FireBaseTokenRepositoryMongo;
import com.tg.avisaai.model.Notificacoes.Notificacao;
import com.tg.avisaai.model.Usuario.Usuario;
import com.tg.avisaai.model.Usuario.UsuarioRepository;

@Service 
public class FireBaseSenderImplementation {

    private final FirebaseMessaging firebaseMessaging;
    private final FireBaseTokenRepositoryMongo fireBaseTokenRepositoryMongo;
    private final UsuarioRepository usuarioRepository;
    private final RegistrarNotificacaoUseCase registrarNotificacaoUseCase;
    private final BuscarInteressadosNaOcorrenciaUseCase buscarInteressadosNaOcorrenciaUseCase;
    public FireBaseSenderImplementation(FirebaseMessaging firebaseMessaging, 
        FireBaseTokenRepositoryMongo fireBaseTokenRepositoryMongo,
        UsuarioRepository usuarioRepository,
        RegistrarNotificacaoUseCase registrarNotificacaoUseCase,
        BuscarInteressadosNaOcorrenciaUseCase buscarInteressadosNaOcorrenciaUseCase){
        this.firebaseMessaging = firebaseMessaging;
        this.fireBaseTokenRepositoryMongo = fireBaseTokenRepositoryMongo;
        this.usuarioRepository = usuarioRepository;
        this.registrarNotificacaoUseCase = registrarNotificacaoUseCase;
        this.buscarInteressadosNaOcorrenciaUseCase = buscarInteressadosNaOcorrenciaUseCase;
    }

    public void registrarFCMToken(String fcmToken, String userId){
        Usuario usuario = usuarioRepository.buscarPeloId(userId);
        FireBaseTokenEntity fireBaseTokenEntity = fireBaseTokenRepositoryMongo.findByUserId(userId).orElse(null);
        if(fireBaseTokenEntity == null){
            fireBaseTokenEntity = new FireBaseTokenEntity(userId, usuario.getEmail().getValue(), fcmToken);
        } else{
            fireBaseTokenEntity.adicionarToken(fcmToken);        
        }
        fireBaseTokenRepositoryMongo.save(fireBaseTokenEntity);

    }

    @Async 
    public void inscreverEmOcorrencia(String userId, String ocorrenciaId){
        FireBaseTokenEntity fireBaseTokenEntity = buscarTokenPeloUserId(userId);
        if(fireBaseTokenEntity == null){
            return;
        }
        String nomeTopico = "ocorrencia-" + ocorrenciaId;
       try {
        List<String> tokens = fireBaseTokenEntity.getFcmTokens()
                                            .stream()
                                            .map(d -> d.getToken())
                                            .toList();

        TopicManagementResponse response = firebaseMessaging.subscribeToTopic(
            tokens,
            nomeTopico
        );

        System.out.println("Tópico: " + nomeTopico);
        System.out.println("Inscrições: " + response.getSuccessCount());
        System.out.println("Falhas: " + response.getFailureCount());

        response.getErrors().forEach(error ->
            System.err.println("Erro FCM: " + error.getReason())
        );

    } catch (FirebaseMessagingException e) {
        throw new ExternalResourceException(
            "Erro ao inscrever usuário no tópico: " + e.getMessage()
        );
    }

    }

    public FireBaseTokenEntity buscarTokenPeloUserId(String userId){
        return fireBaseTokenRepositoryMongo.findByUserId(userId).orElse(null);
    }

    @Async
    public void notificarAtualizacaoStatus(String ocorrenciaId, String novoStatus) {
        
        String nomeTopico = "ocorrencia-" + ocorrenciaId;

        String ocorrenciaMascarada =
            ocorrenciaId.substring(0, 3) + "..." +
            ocorrenciaId.substring(ocorrenciaId.length() - 3);

        

        String titulo = "Atualização na ocorrência " + ocorrenciaMascarada;
        String mensagem = "O status da sua ocorrência " + ocorrenciaId +  " mudou para: " + novoStatus;
        List<String> usuariosInteressados = buscarInteressadosNaOcorrenciaUseCase.executar(ocorrenciaId);
        List<Notificacao> listaNotificacoes = new ArrayList<Notificacao>();
        usuariosInteressados.forEach(
            userId -> listaNotificacoes.add(
                new Notificacao(userId, ocorrenciaId, "MODIFICAÇÃO", novoStatus, mensagem)
        ));
        


        Message message = Message.builder()
            .setTopic(nomeTopico)
            .setNotification(
                Notification.builder()
                    .setTitle(titulo)
                    .setBody(mensagem)
                    .build()
            )
            .putData("ocorrenciaId", ocorrenciaId)
            .build();

        try {
            String messageId = firebaseMessaging.send(message);

            System.out.println("Mensagem aceita pelo Firebase: " + messageId);
            System.out.println("Tópico utilizado: " + nomeTopico);
            registrarNotificacaoUseCase.executarVarias(listaNotificacoes);

        } catch (FirebaseMessagingException e) {
            throw new ExternalResourceException(
                "Erro ao enviar notificação FCM: " + e.getMessage()
            );
        }
}

@Async
public void notificarNovaOcorrencia(
    String adminId,
    String ocorrenciaId,
    String mensagem
) {

    FireBaseTokenEntity tokenEntity = buscarTokenPeloUserId(adminId);

    Notificacao notificacao = new Notificacao(
        adminId,
        ocorrenciaId,
        "CRIADA",
        "PENDENTE",
        mensagem
    );

    registrarNotificacaoUseCase.executarVarias(
        List.of(notificacao)
    );

    if (tokenEntity == null || tokenEntity.getFcmTokens().isEmpty()) {
        return;
    }

    List<String> tokens = tokenEntity.getFcmTokens()
        .stream()
        .map(token -> token.getToken())
        .toList();

    for (String token : tokens) {

        Message message = Message.builder()
            .setToken(token)
            .setNotification(
                Notification.builder()
                    .setTitle("Nova ocorrência atribuída a você")
                    .setBody(mensagem)
                    .build()
            )
            .putData("ocorrenciaId", ocorrenciaId)
            .putData("tipoNotificacao", "CRIADA")
            .putData("tipoStatus", "PENDENTE")
            .build();

        try {

            String messageId = firebaseMessaging.send(message);

            System.out.println(
                "Notificação enviada ao administrador: " + messageId
            );

        } catch (FirebaseMessagingException e) {

            throw new ExternalResourceException(
                "Erro ao notificar administrador: " + e.getMessage()
            );

        }
    }
}


}
