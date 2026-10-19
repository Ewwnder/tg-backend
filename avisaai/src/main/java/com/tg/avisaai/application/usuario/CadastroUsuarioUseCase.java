package com.tg.avisaai.application.usuario;

import java.util.Random;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.tg.avisaai.application.exceptions.DomainException;
import com.tg.avisaai.application.exceptions.EmailSendingException;
import com.tg.avisaai.application.shared.ValidarCodigoService;
import com.tg.avisaai.infrastructure.notifications.MailSenderImplementation;
import com.tg.avisaai.infrastructure.persistence.usuario.CodigoRepositoryMongo;
import com.tg.avisaai.infrastructure.persistence.usuario.UsuarioRepositoryImplementation;
import com.tg.avisaai.model.Usuario.CodigoVerificacao;
import com.tg.avisaai.model.Usuario.Usuario;
import com.tg.avisaai.model.Usuario.UsuarioRepository;
import com.tg.avisaai.model.valueobjects.CPF;
import com.tg.avisaai.model.valueobjects.Email;
import com.tg.avisaai.model.valueobjects.Senha;
import com.tg.avisaai.presentation.dto.usuario.UsuarioCadastroRequest;

import jakarta.mail.MessagingException;
import lombok.val;

@Service
public class CadastroUsuarioUseCase {

    private final UsuarioRepository usuarioRepository;
    private final ValidarCodigoService validarCodigoService;
    private final MailSenderImplementation mailSenderImplementation;
    private final PasswordEncoder passwordEncoder;
    public CadastroUsuarioUseCase(PasswordEncoder passwordEncoder, MailSenderImplementation mailSenderImplementation, UsuarioRepository usuarioRepository, ValidarCodigoService validarCodigoService){
        this.usuarioRepository = usuarioRepository;
        this.validarCodigoService = validarCodigoService;
        this.mailSenderImplementation = mailSenderImplementation;
        this.passwordEncoder = passwordEncoder;
    }

    public void executar(UsuarioCadastroRequest usuarioCadastroRequest) throws Exception{
        
        Usuario usuarioExistente; 
        usuarioExistente = usuarioRepository.buscarPeloEmail(new Email(usuarioCadastroRequest.email()));
        if(usuarioExistente != null){
            if(!usuarioExistente.ehVerificado()){
                CodigoVerificacao codigoVerificacao = validarCodigoService.gerarCodigoVerificacao(usuarioCadastroRequest.email());
                mailSenderImplementation.enviarCodigoVerificacao(usuarioCadastroRequest.email(), usuarioCadastroRequest.nome(), codigoVerificacao.getCodigo());
                throw new DomainException("Já existe um usuário com o e-mail informado com cadastro não finalizado, o código de verificação foi reenviado no endereço de e-mail");
            }
            throw new DomainException("Já existe usuario com o e-mail informado: " + usuarioCadastroRequest.email());
        }

        if(usuarioRepository.existePeloCPF(new CPF((usuarioCadastroRequest.cpf())))){
            throw new DomainException("Já existe usuario com o CPF informado: " + usuarioCadastroRequest.cpf());
        }

       
        

        Senha senha = Senha.create(usuarioCadastroRequest.senha(), passwordEncoder);
        Usuario usuario = new Usuario(
            usuarioCadastroRequest.nome(), 
            usuarioCadastroRequest.email(),
            usuarioCadastroRequest.telefone(),
            usuarioCadastroRequest.cpf(),
            senha);
        
        usuarioRepository.cadastrar(usuario);
        validarCodigoService.gerarCodigoVerificacao(usuarioCadastroRequest.email());
        
       
    }
}
