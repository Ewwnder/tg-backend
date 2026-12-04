package com.tg.avisaai.application.ocorrencia;

import com.tg.avisaai.infrastructure.security.SecurityUtils;
import java.io.ObjectInputFilter.Status;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;

import org.springframework.stereotype.Service;

import com.tg.avisaai.application.exceptions.BusinessException;
import com.tg.avisaai.application.exceptions.DomainException;
import com.tg.avisaai.infrastructure.notifications.FireBaseSenderImplementation;
import com.tg.avisaai.model.Ocorrencia.GrauCriticidade;
import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaRepository;
import com.tg.avisaai.model.Ocorrencia.StatusOcorrencia;
import com.tg.avisaai.model.Ocorrencia.historico.HistoricoOcorrencia;
import com.tg.avisaai.presentation.dto.ocorrencia.OcorrenciaAtualizarRequest;

@Service 
public class AtualizarOcorrenciaUseCase {

    private final SecurityUtils securityUtils;
    private final OcorrenciaRepository ocorrenciaRepository;
    private final FireBaseSenderImplementation fireBaseSenderImplementation;

    public AtualizarOcorrenciaUseCase(OcorrenciaRepository ocorrenciaRepository,
        FireBaseSenderImplementation fireBaseSenderImplementation, SecurityUtils securityUtils
    ){
        this.ocorrenciaRepository = ocorrenciaRepository;
        this.fireBaseSenderImplementation = fireBaseSenderImplementation;
        this.securityUtils = securityUtils;
    }

    public void executar(String ocorrenciaId, OcorrenciaAtualizarRequest request, String urlFoto){
        Ocorrencia ocorrencia = ocorrenciaRepository.buscarPorId(ocorrenciaId);
        if(ocorrencia.getStatusOcorrencia() == StatusOcorrencia.CONCLUIDO || 
        ocorrencia.getStatusOcorrencia() == StatusOcorrencia.ARQUIVADO){
            throw new BusinessException("Não pode atualizar uma ocorrência já concluída ou atualizada");
        }

        StatusOcorrencia statusNovo = StatusOcorrencia.doTexto(request.novoStatus());
        ocorrencia.setStatusOcorrencia(statusNovo);
        
        ocorrencia.getHistoricoOcorrencias().add(new HistoricoOcorrencia(SecurityUtils.getUsuarioIdLogado(), request.descricaoAtualizacao(), statusNovo, urlFoto));
        ocorrenciaRepository.salvar(ocorrencia);
        fireBaseSenderImplementation.notificarAtualizacaoStatus(ocorrenciaId, request.novoStatus());
        

    }

    public void atualizarGrauCriticidade(String ocorrenciaId, String novoGrau){
        Ocorrencia ocorrencia = ocorrenciaRepository.buscarPorId(ocorrenciaId);
        GrauCriticidade grauCriticidade = GrauCriticidade.doTexto(novoGrau);
        Instant dataEstimadaSolucao = ocorrencia.getDataOcorrencia().plus(grauCriticidade.getPrazoDias(), ChronoUnit.DAYS);
        ocorrencia.setGrauCriticidade(grauCriticidade);
        ocorrencia.setDataEstimadaSolucao(dataEstimadaSolucao);
        ocorrenciaRepository.salvar(ocorrencia);
    }

}
