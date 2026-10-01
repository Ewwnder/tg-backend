package com.tg.avisaai.infrastructure.persistence.ocorrencia;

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

}
