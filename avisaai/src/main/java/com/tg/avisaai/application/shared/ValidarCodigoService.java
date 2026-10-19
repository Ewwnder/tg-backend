package com.tg.avisaai.application.shared;


import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Random;

import org.springframework.stereotype.Service;

import com.tg.avisaai.infrastructure.persistence.usuario.CodigoRepositoryMongo;
import com.tg.avisaai.infrastructure.persistence.usuario.UsuarioRepositoryImplementation;
import com.tg.avisaai.model.Usuario.CodigoVerificacao;
import com.tg.avisaai.model.Usuario.Usuario;
import com.tg.avisaai.model.Usuario.UsuarioRepository;
import com.tg.avisaai.model.valueobjects.Email;

import jakarta.validation.constraints.NotBlank;

@Service
public class ValidarCodigoService {
    
    private final CodigoRepositoryMongo codigoRepositoryMongo;
    private final UsuarioRepository usuarioRepositoryImplementation;
    public ValidarCodigoService(CodigoRepositoryMongo codigoRepositoryMongo, UsuarioRepository usuarioRepositoryImplementation){
        this.codigoRepositoryMongo = codigoRepositoryMongo;
        this.usuarioRepositoryImplementation = usuarioRepositoryImplementation;

    }

    public Boolean validarCodigo(String email, String codigo) {
        
        CodigoVerificacao code = codigoRepositoryMongo.findFirstByEmailOrderByDataCriacaoDesc(email).orElse(null);
        if(code ==null) return false;

        String codigoNoBd = code.getCodigo();
        String emailCodigo = code.getEmail();
   
        if(!codigoNoBd.equals(codigo)) return false;
        Email emailVO = new Email(emailCodigo);
        Usuario usuario = usuarioRepositoryImplementation.buscarPeloEmail(emailVO);
        usuario.verificar();
        usuarioRepositoryImplementation.atualizar(usuario);
        return true;
    }

    public CodigoVerificacao gerarCodigoVerificacao(String email){
        static final String CARACTERES = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        static final SecureRandom random = new SecureRandom();
        SecureRandom secureRandom = new SecureRandom();
        String codigo = String.format("%08d", secureRandom.nextInt(99999999));
        CodigoVerificacao codigoVerificacao = new CodigoVerificacao(email, codigo);
        codigoRepositoryMongo.save(codigoVerificacao);
        return codigoVerificacao;
    }   

    public CodigoVerificacao buscarCodigoVerificacaoMaisNovo(String email){
       return codigoRepositoryMongo.findByEmail(email).orElse(null); 
    }

    public void reenviarCodigo(String email) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'reenviarCodigo'");
    }

    
}
