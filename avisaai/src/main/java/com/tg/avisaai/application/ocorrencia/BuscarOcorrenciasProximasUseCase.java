package com.tg.avisaai.application.ocorrencia;

import java.util.List;

import org.springframework.stereotype.Service;

import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaRepository;
import com.tg.avisaai.model.Usuario.UsuarioRepository;
import com.tg.avisaai.presentation.dto.ocorrencia.OcorrenciaResponse;
import com.tg.avisaai.presentation.dto.ocorrencia.OcorrenciaResumidaResponse;

@Service 
public class BuscarOcorrenciasProximasUseCase {

    private final OcorrenciaRepository ocorrenciaRepository;
    private final UsuarioRepository usuarioRepository;

    public BuscarOcorrenciasProximasUseCase(OcorrenciaRepository ocorrenciaRepository, UsuarioRepository usuarioRepository
    ){
        this.ocorrenciaRepository = ocorrenciaRepository;
        this.usuarioRepository = usuarioRepository;
       
    }

    public List<OcorrenciaResumidaResponse> executar(String latitude, String longitude){
        List<Ocorrencia> listaOcorrenciasBanco = ocorrenciaRepository.buscarPorLocalizacaoProxima(latitude, longitude, 0.5);

        List<OcorrenciaResumidaResponse> listarReponse = listaOcorrenciasBanco.stream()
                                .map(ocorrencia -> converterParaResponse(ocorrencia))
                                .toList();

        return listarReponse;
    }

    public OcorrenciaResumidaResponse converterParaResponse(Ocorrencia ocorrencia){
        return new OcorrenciaResumidaResponse(
           ocorrencia.getId(),
            ocorrencia.getCategoriaNome(),
        ocorrencia.getLocalizacao(),
    ocorrencia.getStatusOcorrencia());
    }
}


