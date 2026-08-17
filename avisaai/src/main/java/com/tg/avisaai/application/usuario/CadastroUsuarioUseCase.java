package com.tg.avisaai.application.usuario;

import java.util.Random;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.tg.avisaai.infrastructure.persistence.usuario.UsuarioRepositoryImplementation;
import com.tg.avisaai.model.Usuario.CodigoVerificacao;
import com.tg.avisaai.model.Usuario.Usuario;
import com.tg.avisaai.model.valueobjects.Senha;
import com.tg.avisaai.presentation.dto.usuario.UsuarioCadastroRequest;

@Service
public class CadastroUsuarioUseCase {

    private final UsuarioRepositoryImplementation repository;

    public CadastroUsuarioUseCase(UsuarioRepositoryImplementation repository){
        this.repository = repository;
    }

    public void executar(UsuarioCadastroRequest usuarioCadastroRequest){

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
        
            //MailSender.enviarEmailConfirmação()
        repository.cadastrar(usuario);
    }
}
