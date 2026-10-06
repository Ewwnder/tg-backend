package com.tg.avisaai.application.ocorrencia;

import java.util.List;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaRepository;
import com.tg.avisaai.presentation.dto.ocorrencia.ListagemOcorrenciasResponse;
import com.tg.avisaai.presentation.dto.ocorrencia.OcorrenciaResponse;

@Service 
public class ListarOcorrenciasUseCase {

    private final OcorrenciaRepository ocorrenciaRepository;


    public ListarOcorrenciasUseCase(OcorrenciaRepository ocorrenciaRepository){
        this.ocorrenciaRepository = ocorrenciaRepository;
    }

    public List<ListagemOcorrenciasResponse> executar(Pageable pageable){
    
        Page<Ocorrencia> listaOcorrencias = ocorrenciaRepository.buscarTodasOcorrencias(pageable);
        

        return listaOcorrencias.stream()
            .map(ocorrencia -> converterParaDTO(ocorrencia))
            .toList();
    }

    public ListagemOcorrenciasResponse converterParaDTO(Ocorrencia ocorrencia){
        return new ListagemOcorrenciasResponse(
            ocorrencia.getId(),
            ocorrencia.getCategoriaNome(), 
            ocorrencia.getDataOcorrencia(),
            ocorrencia.getLocalizacao().getLogradouro()
            );
        }
}
