package com.tg.avisaai.application.ocorrencia;

import java.util.List;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaRepository;
import com.tg.avisaai.presentation.dto.ocorrencia.OcorrenciaListagemResponse;

@Service 
public class ListarOcorrenciasUseCase {

    private final OcorrenciaRepository ocorrenciaRepository;


    public ListarOcorrenciasUseCase(OcorrenciaRepository ocorrenciaRepository){
        this.ocorrenciaRepository = ocorrenciaRepository;
    }

    public List<OcorrenciaListagemResponse> executar(String status, String categoria, Boolean feitosPorMim, Pageable pageable){
    
        Page<Ocorrencia> listaOcorrencias = ocorrenciaRepository.buscarTodasOcorrencias(status, categoria, feitosPorMim, pageable);
        

        return listaOcorrencias.stream()
            .map(ocorrencia -> converterParaDTO(ocorrencia))
            .toList();
    }

    public OcorrenciaListagemResponse converterParaDTO(Ocorrencia ocorrencia){
        return new OcorrenciaListagemResponse(
            ocorrencia.getId(),
            ocorrencia.getCategoriaNome(),
            ocorrencia.getStatusOcorrencia().toString(),
            ocorrencia.getDataOcorrencia(),
            ocorrencia.getLocalizacao().getLogradouro()
            );
        }
}
