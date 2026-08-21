package com.tg.avisaai.infrastructure.persistence.ocorrencia;

import org.springframework.stereotype.Repository;

import com.tg.avisaai.model.Ocorrência.Ocorrencia;
import com.tg.avisaai.model.Ocorrência.OcorrenciaRepository;

@Repository
public class OcorrenciaRepositoryImpl implements OcorrenciaRepository{

    private final OcorrenciaRepository ocorrenciaRepository;

    public OcorrenciaRepositoryImpl(OcorrenciaRepository ocorrenciaRepository){
        this.ocorrenciaRepository = ocorrenciaRepository;
    }

    @Override
    public void salvar(Ocorrencia ocorrencia) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'salvar'");
    }

}
