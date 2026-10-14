package com.tg.avisaai.application.usuario;

import org.springframework.stereotype.Service;

import com.tg.avisaai.application.exceptions.BusinessException;
import com.tg.avisaai.application.exceptions.DomainException;
import com.tg.avisaai.application.shared.ValidarCodigoService;
import com.tg.avisaai.infrastructure.notifications.MailSenderImplementation;
import com.tg.avisaai.infrastructure.persistence.usuario.UsuarioRepositoryImplementation;
import com.tg.avisaai.model.Usuario.CodigoVerificacao;
import com.tg.avisaai.model.Usuario.Usuario;
import com.tg.avisaai.model.Usuario.UsuarioRepository;
import com.tg.avisaai.model.valueobjects.Email;
import com.tg.avisaai.model.valueobjects.Telefone;
import com.tg.avisaai.presentation.dto.usuario.UsuarioAtualizarRequest;

import jakarta.mail.MessagingException;

@Service
public class AtualizarUsuarioUseCase {

    private final UsuarioRepository usuarioRepository;
    private final ValidarCodigoService validarCodigoService;
    private final MailSenderImplementation mailSenderImplementation;
   
    public AtualizarUsuarioUseCase(MailSenderImplementation mailSenderImplementation, UsuarioRepository usuarioRepository, ValidarCodigoService validarCodigoService){
        this.usuarioRepository = usuarioRepository;
        this.validarCodigoService = validarCodigoService;
        this.mailSenderImplementation = mailSenderImplementation;
    }

    public void executar(String id, UsuarioAtualizarRequest request){
      
        if(usuarioRepository.existePeloEmail(new Email(request.email()))){
            throw new BusinessException("Já existe usuario com esse e-mail");
        }
        Usuario usuario = usuarioRepository.buscarPeloId(id);
        usuario.setNome(request.nome());
        usuario.setEmail(new Email(request.email()));
        usuario.setTelefone(new Telefone(request.telefone()));
        usuario.setVerificado(false);
        CodigoVerificacao codigo = validarCodigoService.gerarCodigoVerificacao(request.email());
        usuarioRepository.atualizar(usuario);
         
        mailSenderImplementation.enviarCodigoVerificacao(request.email(), request.nome(), codigo.getCodigo());
        
        
    }

}
