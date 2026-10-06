package com.tg.avisaai.application.ocorrencia;

import org.springframework.stereotype.Service;

import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaAvaliacao;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaAvaliacaoRepository;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaRepository;

@Service 
public class AvaliarOcorrenciaUseCase {
    private final OcorrenciaRepository ocorrenciaRepository;
    private final OcorrenciaAvaliacaoRepository ocorrenciaAvaliacaoRepository;

    public AvaliarOcorrenciaUseCase(OcorrenciaRepository ocorrenciaRepository,
        OcorrenciaAvaliacaoRepository ocorrenciaAvaliacaoRepository
    ){
        this.ocorrenciaAvaliacaoRepository = ocorrenciaAvaliacaoRepository;
        this.ocorrenciaRepository = ocorrenciaRepository;
    }

    public void executar(){

    }

    public OcorrenciaAvaliacao buscarOcorrenciaAvaliacao(String userId, String ocorrenciaId){
            
        OcorrenciaAvaliacao ocorrenciaAvaliacao = ocorrenciaAvaliacaoRepository.buscarOcorrenciaAvaliacao(userId, ocorrenciaId);
        return ocorrenciaAvaliacao;

    }
}
