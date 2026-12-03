package com.tg.avisaai.application.ocorrencia;

import com.tg.avisaai.infrastructure.notifications.FireBaseSenderImplementation;
import com.tg.avisaai.infrastructure.persistence.ocorrencia.OcorrenciaAvaliacaoRepositoryMongo;

import com.tg.avisaai.infrastructure.persistence.ocorrencia.OcorrenciaAvaliacaoImpl;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

import org.springframework.stereotype.Service;

import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaRepository;
import com.tg.avisaai.model.Ocorrencia.avaliacao.OcorrenciaAvaliacao;
import com.tg.avisaai.model.Ocorrencia.avaliacao.OcorrenciaAvaliacaoRepository;
import com.tg.avisaai.model.Ocorrencia.avaliacao.TipoAvaliacao;

@Service 
public class AvaliarOcorrenciaUseCase {
    private final OcorrenciaAvaliacaoImpl ocorrenciaAvalicaoImpl;
    private final OcorrenciaAvaliacaoRepositoryMongo ocorrenciaAvaliacaoRepositoryMongo;
    private final OcorrenciaRepository ocorrenciaRepository;
    private final OcorrenciaAvaliacaoRepository ocorrenciaAvaliacaoRepository;
    private final FireBaseSenderImplementation fireBaseSender;
    public AvaliarOcorrenciaUseCase(OcorrenciaRepository ocorrenciaRepository,
        OcorrenciaAvaliacaoRepository ocorrenciaAvaliacaoRepository, 
        OcorrenciaAvaliacaoRepositoryMongo ocorrenciaAvaliacaoRepositoryMongo, 
        OcorrenciaAvaliacaoImpl ocorrenciaAvalicaoImpl,
        FireBaseSenderImplementation fireBaseSender
    ){
        this.ocorrenciaAvaliacaoRepository = ocorrenciaAvaliacaoRepository;
        this.ocorrenciaRepository = ocorrenciaRepository;
        this.ocorrenciaAvaliacaoRepositoryMongo = ocorrenciaAvaliacaoRepositoryMongo;
        this.ocorrenciaAvalicaoImpl = ocorrenciaAvalicaoImpl;
        this.fireBaseSender = fireBaseSender;
    }

    public void executar(String tipoAvaliacao, String ocorrenciaId, String userId){

        TipoAvaliacao novoTipo = TipoAvaliacao.valueOf(tipoAvaliacao.toUpperCase());
        Map<TipoAvaliacao, Consumer<Ocorrencia>> acoesAdicionar = new EnumMap<>(TipoAvaliacao.class);     
        acoesAdicionar.put(TipoAvaliacao.POSITIVA, Ocorrencia::adicionarAvaliacaoPositiva);
        acoesAdicionar.put(TipoAvaliacao.NEGATIVA, Ocorrencia::adicionarAvaliacaoNegativa);

        OcorrenciaAvaliacao ocorrenciaAvaliacao = buscarOcorrenciaAvaliacao(userId, ocorrenciaId);
        Ocorrencia ocorrencia = ocorrenciaRepository.buscarPorId(ocorrenciaId);
        if(ocorrenciaAvaliacao == null){
            acoesAdicionar.get(novoTipo).accept(ocorrencia);
            ocorrenciaAvaliacao = new OcorrenciaAvaliacao(ocorrenciaId, userId, novoTipo);
        } else{
            if(novoTipo != ocorrenciaAvaliacao.getTipoAvaliacao()){
                
                if(novoTipo==TipoAvaliacao.POSITIVA){
                    ocorrencia.adicionarAvaliacaoPositiva();
                    ocorrencia.removerAvaliacaoNegativa();
                }else{
                    ocorrencia.adicionarAvaliacaoNegativa();
                    ocorrencia.removerAvaliacaoPositiva();
                }

           
                ocorrenciaAvaliacao.setTipoAvaliacao(novoTipo);
            } else{
                
                return;
            }
        }
        fireBaseSender.inscreverEmOcorrencia(userId, ocorrenciaId);
        ocorrenciaAvaliacaoRepository.salvar(ocorrenciaAvaliacao);
        ocorrenciaRepository.salvar(ocorrencia);

    }

    public OcorrenciaAvaliacao buscarOcorrenciaAvaliacao(String userId, String ocorrenciaId){
            
        OcorrenciaAvaliacao ocorrenciaAvaliacao = ocorrenciaAvaliacaoRepository.buscarOcorrenciaAvaliacao(userId, ocorrenciaId);
        return ocorrenciaAvaliacao;

    }
}
