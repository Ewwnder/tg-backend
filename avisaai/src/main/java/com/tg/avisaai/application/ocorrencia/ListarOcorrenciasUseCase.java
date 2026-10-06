package com.tg.avisaai.application.ocorrencia;

import java.util.List;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

    public List<OcorrenciaResponse> executar(Pageable pageable){
    
        Page<Ocorrencia> listaOcorrencias = ocorrenciaRepository.buscarTodasOcorrencias(pageable);
        
            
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
