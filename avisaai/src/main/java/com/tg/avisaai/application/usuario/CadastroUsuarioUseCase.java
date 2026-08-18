package com.tg.avisaai.application.usuario;

import java.util.Random;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.tg.avisaai.application.shared.ValidarCodigoService;
import com.tg.avisaai.infrastructure.notifications.MailSenderImplementation;
import com.tg.avisaai.infrastructure.persistence.usuario.CodigoRepositoryMongo;
import com.tg.avisaai.infrastructure.persistence.usuario.UsuarioRepositoryImplementation;
import com.tg.avisaai.model.Usuario.CodigoVerificacao;
import com.tg.avisaai.model.Usuario.Usuario;
import com.tg.avisaai.model.valueobjects.CPF;
import com.tg.avisaai.model.valueobjects.Email;
import com.tg.avisaai.model.valueobjects.Senha;
import com.tg.avisaai.presentation.dto.usuario.UsuarioCadastroRequest;

import jakarta.mail.MessagingException;
import lombok.val;

@Service
public class CadastroUsuarioUseCase {

    private final UsuarioRepositoryImplementation usuarioRepository;
    private final CodigoRepositoryMongo codigoRepository;
    private final MailSenderImplementation mailSenderImplementation;
   
    public CadastroUsuarioUseCase(MailSenderImplementation mailSenderImplementation, UsuarioRepositoryImplementation usuarioRepository, CodigoRepositoryMongo codigoRepositoryMongo){
        this.usuarioRepository = usuarioRepository;
        this.codigoRepository = codigoRepositoryMongo;
        this.mailSenderImplementation = mailSenderImplementation;
    }

    public void executar(UsuarioCadastroRequest usuarioCadastroRequest) throws Exception{
        if(usuarioRepository.existePeloEmail(new Email(usuarioCadastroRequest.email()))){
            throw new IllegalArgumentException("Já existe usuario com esse e-mail");
        }

        if(usuarioRepository.existePelOCPF(new CPF((usuarioCadastroRequest.cpf())))){
            throw new IllegalArgumentException("Já existe usuario com esse CPF");
        }

        String codigo = String.format("%06d", new Random().nextInt(999999));
        PasswordEncoder encoder = new BCryptPasswordEncoder();

        Senha senha = Senha.create(usuarioCadastroRequest.senha(), encoder);
        Usuario usuario = new Usuario(
            usuarioCadastroRequest.nome(), 
            usuarioCadastroRequest.email(),
            usuarioCadastroRequest.telefone(),
            usuarioCadastroRequest.cpf(),
            senha);

        CodigoVerificacao codigoVerificacao = new CodigoVerificacao(usuarioCadastroRequest.email(), codigo);
        codigoRepository.save(codigoVerificacao);
        try {
            mailSenderImplementation.enviarCodigoVerificacao(usuarioCadastroRequest.email(), usuarioCadastroRequest.nome(), codigo);
        } catch (MessagingException e) {
           
            e.printStackTrace();
        }
         
        usuarioRepository.cadastrar(usuario);
    }
}
