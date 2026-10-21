package com.tg.avisaai.application.ocorrencia;

import java.io.ObjectInputFilter.Status;

import org.springframework.stereotype.Service;

import com.tg.avisaai.application.exceptions.BusinessException;
import com.tg.avisaai.application.exceptions.DomainException;
import com.tg.avisaai.infrastructure.notifications.FireBaseSenderImplementation;
import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaRepository;
import com.tg.avisaai.model.Ocorrencia.StatusOcorrencia;

@Service 
public class AtualizarStatusOcorrenciaUseCase {

    private final OcorrenciaRepository ocorrenciaRepository;
    private final FireBaseSenderImplementation fireBaseSenderImplementation;

    public AtualizarStatusOcorrenciaUseCase(OcorrenciaRepository ocorrenciaRepository,
        FireBaseSenderImplementation fireBaseSenderImplementation
    ){
        this.ocorrenciaRepository = ocorrenciaRepository;
        this.fireBaseSenderImplementation = fireBaseSenderImplementation;
    }

    public void executar(String ocorrenciaId, String novoStatus){
        Ocorrencia ocorrencia = ocorrenciaRepository.buscarPorId(ocorrenciaId);
        if(ocorrencia.getStatusOcorrencia() == StatusOcorrencia.CONCLUIDO || 
        ocorrencia.getStatusOcorrencia() == StatusOcorrencia.ARQUIVADO){
            throw new BusinessException("Não pode atualizar uma ocorrência já concluída ou atualizada");
        }

        StatusOcorrencia statusNovo = StatusOcorrencia.doTexto(novoStatus);
        ocorrencia.setStatusOcorrencia(statusNovo);

        ocorrenciaRepository.salvar(ocorrencia);
        fireBaseSenderImplementation.notificarAtualizacaoStatus(ocorrenciaId, novoStatus);
        

    }

}
