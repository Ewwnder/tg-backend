 package com.tg.avisaai.infrastructure.persistence.usuario;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Component;

import com.tg.avisaai.model.Usuario.Role;
import com.tg.avisaai.model.Usuario.Usuario;
import com.tg.avisaai.model.valueobjects.Email;

@Component
public interface UsuarioRepositoryMongo extends MongoRepository<Usuario, String>{

    @Query(value="{'email.value': ?0}")
    Optional<Usuario> findByEmail(String email);

    @Query(value="{'email.value': ?0}", exists = true)
    boolean existsByEmailValue(String value);

    @Query(value="{'cpf.value': ?0}", exists = true)
    boolean existsByCPFvalue(String value);

    @Query(value="{'cpf.value': ?0}")
    Optional<Usuario> findByCpf(String value);


    @Query(value="{'emailProvisorio.value': ?0}")
    Optional<Usuario> findByEmailProvisorio(String email);

    @Query (value="{'role': ?0}")
    public List<Usuario> findAllByRole(Role admin);

}
