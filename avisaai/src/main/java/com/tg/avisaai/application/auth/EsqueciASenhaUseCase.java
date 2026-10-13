package com.tg.avisaai.application.auth;

import com.tg.avisaai.infrastructure.notifications.MailSenderImplementation;
import jakarta.mail.MessagingException;
import org.springframework.stereotype.Service;

import com.tg.avisaai.infrastructure.persistence.security_persistence.RedefinirSenhaTokenRepository;
import com.tg.avisaai.infrastructure.security.security_entities.RedefinirSenhaToken;
import com.tg.avisaai.model.Usuario.Usuario;
import com.tg.avisaai.model.Usuario.UsuarioRepository;
import com.tg.avisaai.model.valueobjects.CPF;
import com.tg.avisaai.presentation.dto.auth.AuthEsqueciASenhaRequest;

import java.time.Instant;

@Service
public class EsqueciASenhaUseCase {

    private final UsuarioRepository usuarioRepository;
    private final RedefinirSenhaTokenRepository redefinirSenhaTokenRepository;
    private final MailSenderImplementation mailSenderImplementation;

    public EsqueciASenhaUseCase(UsuarioRepository usuarioRepository,
        RedefinirSenhaTokenRepository redefinirSenhaTokenRepository,
        MailSenderImplementation mailSenderImplementation
    ){
        this.usuarioRepository = usuarioRepository;
        this.redefinirSenhaTokenRepository = redefinirSenhaTokenRepository;
        this.mailSenderImplementation = mailSenderImplementation;
    }




    public void executar(AuthEsqueciASenhaRequest request)  {

        Usuario usuario = usuarioRepository.buscarPeloCpf(new CPF(request.cpf()));
        if(usuario==null){
            throw new RuntimeException("Usuário com o CPF informado não existe");
        }
        RedefinirSenhaToken tokenExistente = redefinirSenhaTokenRepository.findByUsuarioId(usuario.getId()).orElse(null);
        if(tokenExistente==null){
            tokenExistente = new RedefinirSenhaToken(usuario.getId(), Instant.now().plusMillis(900000));
            redefinirSenhaTokenRepository.save(tokenExistente);
        }

        try {
            mailSenderImplementation.enviarLinkRedefinirSenha(usuario.getEmail().getValue(), usuario.getNome(), tokenExistente.getToken());
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }
    }   
}
