package com.tg.avisaai.application.ocorrencia;

import java.util.List;

import org.springframework.stereotype.Service;

import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaRepository;
import com.tg.avisaai.model.Usuario.UsuarioRepository;
import com.tg.avisaai.presentation.dto.ocorrencia.OcorrenciaResponse;

@Service 
public class BuscarOcorrenciasProximasUseCase {

    private final OcorrenciaRepository ocorrenciaRepository;
    private final UsuarioRepository usuarioRepository;

    public BuscarOcorrenciasProximasUseCase(OcorrenciaRepository ocorrenciaRepository, UsuarioRepository usuarioRepository
    ){
        this.ocorrenciaRepository = ocorrenciaRepository;
        this.usuarioRepository = usuarioRepository;
       
    }

    public List<OcorrenciaResponse> executar(String latitude, String longitude){
        List<Ocorrencia> listaOcorrenciasBanco = ocorrenciaRepository.buscarPorLocalizacaoProxima(latitude, longitude, 0.5);

        List<OcorrenciaResponse> listarReponse = listaOcorrenciasBanco.stream()
                                .map(ocorrencia -> converterParaResponse(ocorrencia))
                                .toList();

        return listarReponse;
    }

    public OcorrenciaResponse converterParaResponse(Ocorrencia ocorrencia){
        return new OcorrenciaResponse(
            ocorrencia.getCategoriaNome(), 
            ocorrencia.getDescricao(), 
            ocorrencia.getDataOcorrencia(), 
            ocorrencia.getUrlFoto(), 
            ocorrencia.getLocalizacao(), 
            ocorrencia.getAvaliacoesPositivas(), 
            ocorrencia.getAvaliacoesNegativas(), 
            ocorrencia.getStatusOcorrencia());
    }
}


