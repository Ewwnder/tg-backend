package com.tg.avisaai.application.shared;


import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.tg.avisaai.infrastructure.persistence.usuario.CodigoRepositoryMongo;
import com.tg.avisaai.infrastructure.persistence.usuario.UsuarioRepositoryImplementation;
import com.tg.avisaai.model.Usuario.CodigoVerificacao;
import com.tg.avisaai.model.Usuario.Usuario;
import com.tg.avisaai.model.Usuario.UsuarioRepository;
import com.tg.avisaai.model.valueobjects.Email;

@Service
public class ValidarCodigoService {
    
    private final CodigoRepositoryMongo codigoRepositoryMongo;
    private final UsuarioRepositoryImplementation usuarioRepositoryImplementation;
    public ValidarCodigoService(CodigoRepositoryMongo codigoRepositoryMongo, UsuarioRepositoryImplementation usuarioRepositoryImplementation){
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
        usuario.setVerificado(true);
        usuarioRepositoryImplementation.atualizar(usuario);
        return true;
    }

    
}
