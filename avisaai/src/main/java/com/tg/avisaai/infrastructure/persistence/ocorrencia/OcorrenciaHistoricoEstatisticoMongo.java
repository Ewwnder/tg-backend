package com.tg.avisaai.infrastructure.persistence.ocorrencia;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.transaction.annotation.Transactional;

import com.mongodb.client.result.UpdateResult;
import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.model.Ocorrencia.StatusOcorrencia;
import com.tg.avisaai.model.Ocorrencia.historico.AgrupamentoHistorico;
import com.tg.avisaai.model.Ocorrencia.historico.HistoricoEstatistico;
import com.tg.avisaai.model.Ocorrencia.historico.HistoricoEstatisticoRepository;
import com.tg.avisaai.application.exceptions.*;
public class OcorrenciaHistoricoEstatisticoMongo implements HistoricoEstatisticoRepository {

     private final MongoTemplate mongoTemplate;

    public OcorrenciaHistoricoEstatisticoMongo(
        MongoTemplate mongoTemplate
    ) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public HistoricoEstatistico buscarPorPeriodo(String periodo) {

        return mongoTemplate.findById(
            periodo,
            HistoricoEstatistico.class
        );
    }

    @Override
    @Transactional(transactionManager = "mongoTransactionManager")
    public boolean consolidar(
        String ocorrenciaId,
        String periodo,
        AgrupamentoHistorico agrupamento
    ) {

        if (agrupamento.quantidade() != 1) {
            throw new ExternalResourceException(
                "A consolidação deve ocorrer individualmente."
            );
        }

        StatusOcorrencia statusFinal =
            StatusOcorrencia.valueOf(agrupamento.status());

        if (statusFinal != StatusOcorrencia.CONCLUIDO
                && statusFinal != StatusOcorrencia.ARQUIVADO) {

            throw new BusinessException(
                "A ocorrência precisa estar finalizada."
            );
        }

        // 1. Verifica e marca a ocorrência como consolidada.

        Query query = new Query(
            Criteria.where("id").is(ocorrenciaId)
                .and("historicoConsolidado").ne(true)
                .and("statusOcorrencia").is(statusFinal)
        );

        Update update = new Update()
            .set("historicoConsolidado", true);

        UpdateResult resultado = mongoTemplate.updateFirst(
            query,
            update,
            Ocorrencia.class
        );

        // 2. Verifica se a ocorrência pôde ser marcada.

        if (resultado.getModifiedCount() == 0) {

            Ocorrencia ocorrencia = mongoTemplate.findById(
                ocorrenciaId,
                Ocorrencia.class
            );

            if (ocorrencia == null) {
                throw new NotFoundException(
                    "Ocorrência não encontrada: " + ocorrenciaId
                );
            }

            if (ocorrencia.isHistoricoConsolidado()) {
                return false;
            }

            throw new ExternalResourceException(
                "Não foi possível consolidar a ocorrência: "
                    + ocorrenciaId
            );
        }

        // 3. Busca o histórico do mês de referência.

        HistoricoEstatistico historico =
            buscarPorPeriodo(periodo);

        // 4. Cria o histórico caso o mês ainda não exista.

        if (historico == null) {
            historico = new HistoricoEstatistico(periodo);
        }

        // 5. Adiciona a ocorrência ao agrupamento correspondente.

        historico.adicionarAgrupamento(agrupamento);

        // 6. Persiste o histórico atualizado.

        mongoTemplate.save(historico);

        return true;
    }

}
