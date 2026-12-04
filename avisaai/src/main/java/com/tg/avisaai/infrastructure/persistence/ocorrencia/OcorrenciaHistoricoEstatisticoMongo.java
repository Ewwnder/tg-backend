package com.tg.avisaai.infrastructure.persistence.ocorrencia;

import java.time.Instant;
import java.util.List;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mongodb.client.result.UpdateResult;
import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.model.Ocorrencia.StatusOcorrencia;
import com.tg.avisaai.model.Ocorrencia.historico.AgrupamentoHistorico;
import com.tg.avisaai.model.Ocorrencia.historico.HistoricoEstatistico;
import com.tg.avisaai.model.Ocorrencia.historico.HistoricoEstatisticoRepository;
import com.tg.avisaai.application.exceptions.*;

@Repository
public class OcorrenciaHistoricoEstatisticoMongo implements HistoricoEstatisticoRepository {

     private final MongoTemplate mongoTemplate;

    public OcorrenciaHistoricoEstatisticoMongo(
        MongoTemplate mongoTemplate
    ) {
        this.mongoTemplate = mongoTemplate;
    }

    //BUSCAR OCORRÊNCIAS FINALIZADAS ANTES DO LIMITE

    @Override
    public List<Ocorrencia> buscarFinalizadasAntesDe(
        Instant limite
    ) {

        Query query = new Query(
            criteriosFinalizadas(limite)
        );

        return mongoTemplate.find(
            query,
            Ocorrencia.class
        );
    }

    // CONSOLIDAR HISTÓRICO ESTATÍSTICO

    @Override
    @Transactional(transactionManager = "mongoTransactionManager")
    public boolean consolidarHistorico(
        String ocorrenciaId,
        Instant limite,
        String periodo,
        AgrupamentoHistorico agrupamento
    ) {

        Query queryOcorrencia = new Query(
            criteriosFinalizadas(limite)
                .and("_id").is(ocorrenciaId)
        );

        Ocorrencia ocorrencia = mongoTemplate.findOne(
            queryOcorrencia,
            Ocorrencia.class
        );

        if (ocorrencia == null) {
            return false;
        }

        // Se já foi contabilizada anteriormente,
        // permite continuar para a exclusão das fotos.

        if (ocorrencia.isHistoricoConsolidado()) {
            return true;
        }

        // MARCAR A OCORRÊNCIA COMO CONSOLIDADA

        Query queryConsolidacao = new Query(
            criteriosFinalizadas(limite)
                .and("_id").is(ocorrenciaId)
                .and("historicoConsolidado").ne(true)
        );

        Update update = new Update()
            .set("historicoConsolidado", true);

        long modificados = mongoTemplate.updateFirst(
            queryConsolidacao,
            update,
            Ocorrencia.class
        ).getModifiedCount();

        if (modificados == 0) {
            return false;
        }

        // BUSCAR HISTÓRICO DO MÊS

        HistoricoEstatistico historico =
            mongoTemplate.findById(
                periodo,
                HistoricoEstatistico.class
            );

        // CASO NÃO EXISTA, CRIAR

        if (historico == null) {

            historico = new HistoricoEstatistico(
                periodo
            );
        }

        // ADICIONAR OS DADOS DA OCORRÊNCIA

        historico.adicionarAgrupamento(
            agrupamento
        );

        // PERSISTIR HISTÓRICO

        mongoTemplate.save(historico);

        return true;
    }

    // CRITÉRIOS COMPARTILHADOS

    private Criteria criteriosFinalizadas(Instant limite) {

    return Criteria.where("statusOcorrencia")
        .in(
            StatusOcorrencia.CONCLUIDO,
            StatusOcorrencia.ARQUIVADO
        )
        .and("historicoOcorrencias")
        .elemMatch(
            Criteria.where("status")
                .in(
                    StatusOcorrencia.CONCLUIDO,
                    StatusOcorrencia.ARQUIVADO
                )
                .and("dataEnvio")
                .lte(limite)
        )
        .norOperator(
            Criteria.where("historicoOcorrencias")
                .elemMatch(
                    Criteria.where("status")
                        .in(
                            StatusOcorrencia.CONCLUIDO,
                            StatusOcorrencia.ARQUIVADO
                        )
                        .and("dataEnvio")
                        .gt(limite)
                )
        );
}

    // EXCLUIR OCORRÊNCIA DEFINITIVAMENTE

   @Override
    @Transactional(transactionManager = "mongoTransactionManager")
    public boolean excluirOcorrencia(
        String ocorrenciaId,
        Instant limite
    ) {

        // BUSCAR OCORRÊNCIA ELEGÍVEL PARA EXCLUSÃO

        Query queryOcorrencia = new Query(
            criteriosFinalizadas(limite)
                .and("_id").is(ocorrenciaId)
                .and("historicoConsolidado").is(true)
        );

        // EXCLUIR OCORRÊNCIA

        long ocorrenciasExcluidas = mongoTemplate.remove(
            queryOcorrencia,
            Ocorrencia.class
        ).getDeletedCount();

        if (ocorrenciasExcluidas == 0) {
            return false;
        }

        // EXCLUIR TODAS AS AVALIAÇÕES ASSOCIADAS

        Query queryAvaliacoes = new Query(
            Criteria.where("ocorrenciaId").is(ocorrenciaId)
        );

        long avaliacoesExcluidas = mongoTemplate.remove(
            queryAvaliacoes,
            "ocorrencias_avaliacao"
        ).getDeletedCount();

        System.out.println(
            "Ocorrência excluída: " + ocorrenciaId
            + " | Avaliações excluídas: " + avaliacoesExcluidas);

        return true;
    }
}
