package com.tg.avisaai.infrastructure.persistence.ocorrencia;

import java.util.List;

import org.springframework.data.geo.Circle;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.stereotype.Repository;

import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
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
        System.out.println("DEBUG REPO -> LAT: " + latitude + " | LON: " + longitude + " | RAIO: " + raio);
        double lat = Double.parseDouble(latitude);
        double longi = Double.parseDouble(longitude);
        System.out.println("DEBUG REPO -> LAT: " + lat + " | LON: " + longi + " | RAIO: " + raio);
       
        Point centro = new Point(longi, lat);
        Circle areaBusca = new Circle(centro, new Distance(raio, Metrics.KILOMETERS));
        System.out.print(areaBusca+"\n\n\n");
        return ocorrenciaRepository.findByGeoLocalizacaoWithin(areaBusca);
    }

}
