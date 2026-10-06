package com.tg.avisaai.infrastructure.persistence.ocorrencia;

import java.util.List;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.geo.Circle;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.stereotype.Repository;

import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaAvaliacao;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaRepository;

@Repository
public class OcorrenciaRepositoryImpl implements OcorrenciaRepository{

    private final OcorrenciaRepositoryMongo ocorrenciaRepository;

    public OcorrenciaRepositoryImpl(OcorrenciaRepositoryMongo ocorrenciaRepository){
        this.ocorrenciaRepository = ocorrenciaRepository;
    }

    @Override
    public void salvar(Ocorrencia ocorrencia) {
        ocorrenciaRepository.save(ocorrencia);
    }

    @Override
    public List<Ocorrencia> buscarPorLocalizacaoProxima(String latitude, String longitude, double raio) {
        double lat = Double.parseDouble(latitude);
        double longi = Double.parseDouble(longitude);
       
       
        Point centro = new Point(longi, lat);
        Circle areaBusca = new Circle(centro, new Distance(raio, Metrics.KILOMETERS));
        return ocorrenciaRepository.findByGeoLocalizacaoWithin(areaBusca);
    }

    @Override
    public Page<Ocorrencia> buscarTodasOcorrencias(Pageable pageable) {
        return ocorrenciaRepository.findAll(pageable);
    }

    @Override
    public Ocorrencia buscarPorId(String id) {
        return ocorrenciaRepository.findById(id).orElseThrow(() -> new RuntimeException("Nao achou"));
    }



}
