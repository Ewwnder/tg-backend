package com.tg.avisaai.application.ocorrencia;

import org.springframework.stereotype.Service;

import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaRepository;
import com.tg.avisaai.presentation.dto.ocorrencia.OcorrenciaCompletaResponse;
@Service 
public class BuscarOcorrenciaPorIdUseCase {
    private final OcorrenciaRepository ocorrenciaRepository;

    public BuscarOcorrenciaPorIdUseCase(OcorrenciaRepository ocorrenciaRepository){
        this.ocorrenciaRepository = ocorrenciaRepository;
    }

    public OcorrenciaCompletaResponse executar(String id){

        Ocorrencia ocorrencia = ocorrenciaRepository.buscarPorId(id);
        
        return converterParaDTO(ocorrencia);
    }

    public OcorrenciaCompletaResponse converterParaDTO(Ocorrencia ocorrencia){
        return new OcorrenciaCompletaResponse(ocorrencia.getId(), ocorrencia.getCategoriaNome(), ocorrencia.getDescricao(), ocorrencia.getDataOcorrencia(), ocorrencia.getUrlFoto(), ocorrencia.getLocalizacao(), ocorrencia.getAvaliacoesNegativas(), ocorrencia.getAvaliacoesNegativas(), ocorrencia.getStatusOcorrencia());
    }

}
