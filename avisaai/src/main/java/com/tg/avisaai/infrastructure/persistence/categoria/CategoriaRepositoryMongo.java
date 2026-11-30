package com.tg.avisaai.infrastructure.persistence.categoria;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import com.tg.avisaai.model.Categoria.Categoria;
import com.tg.avisaai.model.Ocorrencia.StatusOcorrencia;

public interface CategoriaRepositoryMongo extends MongoRepository<Categoria, String> {

    @Query(value="{'nome': ?0}", exists = true)
    boolean exitsByNome(String nome);

    List<Categoria> findAllByIdIn(List<String> ids);

    boolean existsByCategoriaIdAndStatusOcorrenciaIn(String categoriaId, List<StatusOcorrencia> status);
}
