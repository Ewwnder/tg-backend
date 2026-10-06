package com.tg.avisaai.application.ocorrencia;

import org.springframework.stereotype.Service;

import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaAvaliacao;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaRepository;
import com.tg.avisaai.model.Ocorrencia.TipoAvaliacao;
import com.tg.avisaai.presentation.dto.ocorrencia.OcorrenciaCompletaResponse;
@Service 
public class BuscarOcorrenciaPorIdUseCase {
    private final OcorrenciaRepository ocorrenciaRepository;
    private final AvaliarOcorrenciaUseCase avaliarOcorrenciaUseCase;


    public BuscarOcorrenciaPorIdUseCase(OcorrenciaRepository ocorrenciaRepository, AvaliarOcorrenciaUseCase avaliarOcorrenciaUseCase){
        this.ocorrenciaRepository = ocorrenciaRepository;
        this.avaliarOcorrenciaUseCase = avaliarOcorrenciaUseCase;
    }

    public OcorrenciaCompletaResponse executar(String id, String usuarioId){

        Ocorrencia ocorrencia = ocorrenciaRepository.buscarPorId(id);
        OcorrenciaAvaliacao ocorrenciaAvaliacao = avaliarOcorrenciaUseCase.buscarOcorrenciaAvaliacao(usuarioId, id);
        return converterParaDTO(ocorrencia, ocorrenciaAvaliacao);
    }

    public OcorrenciaCompletaResponse converterParaDTO(Ocorrencia ocorrencia, OcorrenciaAvaliacao ocorrenciaAvaliacao){
        String tipoAvaliacao;
        Boolean jaAvaliou;
        if(ocorrenciaAvaliacao != null){
            tipoAvaliacao = ocorrenciaAvaliacao.getTipoAvaliacao().toString();
            jaAvaliou = true;
        }else{
            tipoAvaliacao = TipoAvaliacao.NULA.toString();
            jaAvaliou = false;
        }
        return new OcorrenciaCompletaResponse(ocorrencia.getId(), ocorrencia.getCategoriaNome(), ocorrencia.getDescricao(), ocorrencia.getDataOcorrencia(), ocorrencia.getUrlFoto(), ocorrencia.getLocalizacao(), ocorrencia.getAvaliacoesPositivas(), ocorrencia.getAvaliacoesNegativas(), ocorrencia.getStatusOcorrencia(), jaAvaliou, tipoAvaliacao);
    }

}
