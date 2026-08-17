package com.tg.avisaai.infrastructure.persistence.usuario;

import org.springframework.stereotype.Repository;

import com.tg.avisaai.model.Usuario.Usuario;
import com.tg.avisaai.model.Usuario.UsuarioRepository;

@Repository
public class UsuarioRepositoryImplementation implements UsuarioRepository{

    private final UsuarioRepositoryMongo repoMongo;

    public UsuarioRepositoryImplementation(UsuarioRepositoryMongo repoMongo){
        this.repoMongo = repoMongo;
    }


    public void cadastrar(Usuario usuario) {
        this.repoMongo.save(usuario);
        System.out.print("Usuario salvo! Verifique o MongoDB");
    }

}
