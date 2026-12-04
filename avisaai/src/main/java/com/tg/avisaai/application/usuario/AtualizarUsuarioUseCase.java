package com.tg.avisaai.application.usuario;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.tg.avisaai.application.exceptions.BusinessException;
import com.tg.avisaai.application.exceptions.DomainException;
import com.tg.avisaai.application.exceptions.NotAuthenticatedException;
import com.tg.avisaai.application.shared.ValidarCodigoService;
import com.tg.avisaai.infrastructure.mail.MailSenderImplementation;
import com.tg.avisaai.infrastructure.persistence.usuario.UsuarioRepositoryImplementation;
import com.tg.avisaai.model.Usuario.CodigoVerificacao;
import com.tg.avisaai.model.Usuario.Usuario;
import com.tg.avisaai.model.Usuario.UsuarioRepository;
import com.tg.avisaai.model.valueobjects.Email;
import com.tg.avisaai.model.valueobjects.Telefone;
import com.tg.avisaai.model.valueobjects.Senha;

import com.tg.avisaai.presentation.dto.usuario.UsuarioAtualizarRequest;

import jakarta.mail.MessagingException;

@Service
public class AtualizarUsuarioUseCase {

    private final UsuarioRepository usuarioRepository;
    private final ValidarCodigoService validarCodigoService;
    private final MailSenderImplementation mailSenderImplementation;
    private final PasswordEncoder passwordEncoder;
   
    public AtualizarUsuarioUseCase(MailSenderImplementation mailSenderImplementation,
        PasswordEncoder encoder, UsuarioRepository usuarioRepository, ValidarCodigoService validarCodigoService){
        this.usuarioRepository = usuarioRepository;
        this.validarCodigoService = validarCodigoService;
        this.mailSenderImplementation = mailSenderImplementation;
        this.passwordEncoder = encoder;
    }

    public void executar(String id, UsuarioAtualizarRequest request){
        Usuario usuario = usuarioRepository.buscarPeloId(id);

        if(!usuario.getSenha().matches(request.senhaAtual(), passwordEncoder)){
            throw new NotAuthenticatedException("Senha atual está incorreta");
        }   
        Email emailCheck = new Email(request.email());
        boolean usuarioAtualizandoComEmailAtual = emailCheck.equals(usuario.getEmail());
        boolean jaExisteEmailCadastrado = usuarioRepository.existePeloEmail(emailCheck);
        if(request.email()!=null && (!usuarioAtualizandoComEmailAtual && jaExisteEmailCadastrado)){
            throw new BusinessException("Já existe usuario com esse e-mail");
        }
        if(request.nome()!=null && !request.nome().isBlank()) usuario.setNome(request.nome());
        if(request.email()!=null && !request.email().isBlank()) {
            usuario.setEmailProvisorio(new Email(request.email()));
            validarCodigoService.gerarCodigoVerificacao(request.email());
        }
        if(request.telefone()!=null && !request.telefone().isBlank()) usuario.setTelefone(new Telefone(request.telefone()));
        if(request.novaSenha()!=null && !request.novaSenha().isBlank() && request.novaSenha().equals(request.confirmarNovaSenha())){
            usuario.alterarSenha(request.novaSenha(), passwordEncoder);
        }
        usuarioRepository.atualizar(usuario);
     
        
    }

}
