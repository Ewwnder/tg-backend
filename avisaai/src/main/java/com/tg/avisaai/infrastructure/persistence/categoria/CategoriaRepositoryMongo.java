package com.tg.avisaai.infrastructure.persistence.categoria;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import com.tg.avisaai.model.Categoria.Categoria;

public interface CategoriaRepositoryMongo extends MongoRepository<Categoria, String> {

    @Query(value="{'nome': ?0}", exists = true)
    boolean exitsByNome(String nome);

}
