package com.tg.avisaai.application.ocorrencia;

import java.util.List;

import org.springframework.stereotype.Service;

import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaRepository;
import com.tg.avisaai.presentation.dto.ocorrencia.OcorrenciaResponse;

@Service 
public class ListarOcorrenciasUseCase {

    private final OcorrenciaRepository ocorrenciaRepository;


    public ListarOcorrenciasUseCase(OcorrenciaRepository ocorrenciaRepository){
        this.ocorrenciaRepository = ocorrenciaRepository;
    }

    public List<OcorrenciaResponse> executar(){
    
        List<Ocorrencia> listaOcorrencias = ocorrenciaRepository.buscarTodasOcorrencias();
        return listaOcorrencias.stream()
            .map(ocorrencia -> converterParaDTO(ocorrencia))
            .toList();
    }

    public OcorrenciaResponse converterParaDTO(Ocorrencia ocorrencia){
        return new OcorrenciaResponse(
            ocorrencia.getCategoriaNome(), 
            ocorrencia.getDescricao(),
            ocorrencia.getDataOcorrencia(),
            ocorrencia.getUrlFoto(),
            ocorrencia.getLocalizacao(),
            ocorrencia.getAvaliacoesPositivas(),
            ocorrencia.getAvaliacoesPositivas(),
            ocorrencia.getStatusOcorrencia());
    }
}
