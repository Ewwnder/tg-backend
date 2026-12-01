package com.tg.avisaai.infrastructure.persistence.ocorrencia;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.geo.Circle;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.Point;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.model.Ocorrencia.StatusOcorrencia;


public interface OcorrenciaRepositoryMongo extends MongoRepository<Ocorrencia, String> {

    List<Ocorrencia> findByGeoLocalizacaoWithin(Circle circle);
    Page<Ocorrencia> findAll(Pageable pageable);
    List<Ocorrencia> findByCategoriaIdAndGeoLocalizacaoNear(
            String categoriaId,
            Point ponto,
            Distance distancia
        );

    @Query(value = "{ 'categoriaId': ?0, 'statusOcorrencia': { '$in': ?1 } }", exists = true)
    boolean existsByCategoriaIdAndStatusOcorrenciaIn(String categoriaId, List<StatusOcorrencia> status);
}   