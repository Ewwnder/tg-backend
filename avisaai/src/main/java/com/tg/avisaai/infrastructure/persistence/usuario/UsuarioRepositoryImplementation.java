package com.tg.avisaai.infrastructure.persistence.usuario;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.tg.avisaai.model.Usuario.Role;
import com.tg.avisaai.model.Usuario.Usuario;
import com.tg.avisaai.model.Usuario.UsuarioRepository;
import com.tg.avisaai.model.valueobjects.CPF;
import com.tg.avisaai.model.valueobjects.Email;
import com.tg.avisaai.application.exceptions.NotFoundException;

@Repository
public class UsuarioRepositoryImplementation implements UsuarioRepository{

    private final UsuarioRepositoryMongo repoMongo;

    public UsuarioRepositoryImplementation(UsuarioRepositoryMongo repoMongo){
        this.repoMongo = repoMongo;
    }


    public void cadastrar(Usuario usuario) throws Exception {
       
        repoMongo.save(usuario);
        System.out.print("Usuario salvo! Verifique o MongoDB");
    }

    @Override
    public Usuario buscarPeloEmail(Email email) {
     return repoMongo.findByEmail(email.getValue())
            .orElseThrow(() -> new NotFoundException("Usuário não encontrado para o e-mail informado"));
    }


    @Override
    public void atualizar(Usuario usuario) {
        usuario.setUltimaAtualizacao((Instant.now()));
        repoMongo.save(usuario);
    }
    

    @Override
    public boolean existePeloEmail(Email email) {
        return repoMongo.existsByEmailValue(email.getValue());
    }


    @Override
    public boolean existePeloCPF(CPF cpf) {
        return repoMongo.existsByCPFvalue(cpf.getValue());
    }


    public Usuario buscarPeloId(String id) {
        return repoMongo.findById(id).orElseThrow(()-> new NotFoundException("Usuário com o id informado não existe"));
    }



    @Override
    public Usuario buscarPeloCpf(CPF cpf) {
        return repoMongo.findByCpf(cpf.getValue()).orElseThrow(()-> new NotFoundException("Usuário com o cpf informado não existe"));
    }


    @Override
    public Usuario buscarPeloEmailProvisorio(Email email) {
      return repoMongo.findByEmailProvisorio(email.getValue()).orElse(null);
    }


    @Override
    public List<Usuario> buscarPelosIds(List<String> ids) {
        return repoMongo.findAllById(ids);
    }

    @Override
    public List<Usuario> buscarTodosAdministradores() {
        return repoMongo.findAllByRole(Role.ADMIN);
    }



}
