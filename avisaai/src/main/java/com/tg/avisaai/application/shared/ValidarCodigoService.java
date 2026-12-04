package com.tg.avisaai.application.shared;


import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Random;

import org.springframework.stereotype.Service;

import com.tg.avisaai.infrastructure.mail.MailSenderImplementation;
import com.tg.avisaai.infrastructure.persistence.usuario.CodigoRepositoryMongo;
import com.tg.avisaai.infrastructure.persistence.usuario.UsuarioRepositoryImplementation;
import com.tg.avisaai.model.Usuario.CodigoVerificacao;
import com.tg.avisaai.model.Usuario.Usuario;
import com.tg.avisaai.model.Usuario.UsuarioRepository;
import com.tg.avisaai.model.valueobjects.Email;
import com.tg.avisaai.application.exceptions.*;
import jakarta.validation.constraints.NotBlank;

@Service
public class ValidarCodigoService {
    
    private final CodigoRepositoryMongo codigoRepositoryMongo;
    private final UsuarioRepository usuarioRepositoryImplementation;
    private final MailSenderImplementation mailSenderImplementation;
    public ValidarCodigoService(CodigoRepositoryMongo codigoRepositoryMongo, 
        UsuarioRepository usuarioRepositoryImplementation,
        MailSenderImplementation mailSenderImplementation){
        this.codigoRepositoryMongo = codigoRepositoryMongo;
        this.usuarioRepositoryImplementation = usuarioRepositoryImplementation;
        this.mailSenderImplementation = mailSenderImplementation;
    }

    public Boolean validarCodigo(String email, String codigo) {
        
        CodigoVerificacao code = codigoRepositoryMongo.findFirstByEmailOrderByDataCriacaoDesc(email).orElse(null);
        if(code ==null) return false;

        String codigoNoBd = code.getCodigo();
        String emailCodigo = code.getEmail();
        
        if(!codigoNoBd.equals(codigo)) return false;
        Email emailVO = new Email(emailCodigo);

        Usuario usuario = usuarioRepositoryImplementation
            .buscarPeloEmailProvisorio(emailVO);

        if (usuario != null) {
            usuario.setEmail(usuario.getEmailProvisorio());
            usuario.setEmailProvisorio(null);
        } else {
            usuario = usuarioRepositoryImplementation.buscarPeloEmail(emailVO);

            if (usuario == null) {
                return false;
            }
        }

        usuario.verificar();
        usuarioRepositoryImplementation.atualizar(usuario);
        return true;
    }

public void gerarCodigoVerificacao(String email) {

        Email emailVO = new Email(email);

        Usuario usuario = usuarioRepositoryImplementation
            .buscarPeloEmailProvisorio(emailVO);

        if (usuario == null) {
            usuario = usuarioRepositoryImplementation
                .buscarPeloEmail(emailVO);
        }

        if (usuario == null) {
            throw new NotFoundException(
                "Usuário não encontrado."
            );
        }

        String CARACTERES =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

        SecureRandom random = new SecureRandom();

        StringBuilder sb = new StringBuilder(8);

        for (int i = 0; i < 8; i++) {
            sb.append(
                CARACTERES.charAt(
                    random.nextInt(CARACTERES.length())
                )
            );
        }

        String codigo = sb.toString();

        CodigoVerificacao codigoVerificacao =
            new CodigoVerificacao(email, codigo);

        codigoRepositoryMongo.save(codigoVerificacao);

        mailSenderImplementation.enviarCodigoVerificacao(
            email,
            usuario.getNome(),
            codigo
        );
    }

    
}
