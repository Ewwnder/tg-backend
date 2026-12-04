package com.tg.avisaai.infrastructure.persistence.ocorrencia;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.geo.Circle;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import com.tg.avisaai.application.exceptions.NotFoundException;
import com.tg.avisaai.application.exceptions.RequisicaoInvalidaException;

import com.tg.avisaai.infrastructure.security.SecurityUtils;
import com.tg.avisaai.model.Ocorrencia.GrauCriticidade;
import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaRepository;
import com.tg.avisaai.model.Ocorrencia.StatusOcorrencia;
import com.tg.avisaai.model.Ocorrencia.avaliacao.OcorrenciaAvaliacao;

import software.amazon.awssdk.services.s3.endpoints.internal.Value.Bool;

@Repository
public class OcorrenciaRepositoryImpl implements OcorrenciaRepository{

    private final OcorrenciaRepositoryMongo ocorrenciaRepository;
    private final MongoTemplate mongoTemplate;
    public OcorrenciaRepositoryImpl(OcorrenciaRepositoryMongo ocorrenciaRepository, 
        MongoTemplate mongoTemplate){
        this.ocorrenciaRepository = ocorrenciaRepository;
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public void salvar(Ocorrencia ocorrencia) {
        ocorrenciaRepository.save(ocorrencia);
    }

    @Override
    public List<Ocorrencia> buscarPorLocalizacaoProxima(String latitude, String longitude, double raio) {
        double lat = Double.parseDouble(latitude);
        double longi = Double.parseDouble(longitude);
       
       
        Point centro = new Point(longi, lat);
        Circle areaBusca = new Circle(centro, new Distance(raio, Metrics.KILOMETERS));
        return ocorrenciaRepository.findByGeoLocalizacaoWithin(areaBusca);
    }

    @Override
    public Page<Ocorrencia> buscarTodasOcorrencias(String status, String categoria, Boolean feitosPorMim, Pageable pageable) {
        Query query = new Query();
        List<Criteria> criterios = new ArrayList<>();



        if(status!=null && !status.isBlank()){
            criterios.add(Criteria.where("statusOcorrencia").is(status.toUpperCase()));
        }

        if(categoria !=null && !categoria.isBlank()){
            criterios.add(Criteria.where("categoriaId").is(categoria));
        }
        if(Boolean.TRUE.equals(feitosPorMim)){
            criterios.add(Criteria.where("usuarioId").is(SecurityUtils.getUsuarioIdLogado()));
        }

        if(!criterios.isEmpty()){
            query.addCriteria(new Criteria().andOperator(criterios.toArray(new Criteria[0])));
        }
        long total = mongoTemplate.count(query, Ocorrencia.class);

        query.with(pageable);

        List<Ocorrencia> resultado = mongoTemplate.find(query, Ocorrencia.class);

        return new PageImpl<>(resultado, pageable, total);
    }

    @Override
    public Ocorrencia buscarPorId(String id) {
        return ocorrenciaRepository.findById(id).orElseThrow(() -> new NotFoundException("Ocorrência com id informado não existe"));
    }

    @Override
    public List<Ocorrencia> buscarPorLocalizacaoProximaSugestao(Double latitude, Double longitude, String categoriaId,
            double raioMetros) {
        Point ponto = new Point(longitude, latitude);

        Distance distancia = new Distance(
            raioMetros / 1000.0,
            Metrics.KILOMETERS
        );

    return ocorrenciaRepository
        .findByCategoriaIdAndGeoLocalizacaoNear(
            categoriaId,
            ponto,
            distancia
        );
    }

    @Override
    public List<Ocorrencia> buscarParaRelatorio(Instant dataInicial, Instant dataFinal, List<String> bairros, List<StatusOcorrencia> status, List<GrauCriticidade> grausCriticidade) {
        
    
        Query query = new Query();

        List<Criteria> criterios = new ArrayList<>();

        criterios.add(
            Criteria.where("dataOcorrencia")
                .gte(dataInicial)
                .lt(dataFinal)
        );

        if (bairros != null && !bairros.isEmpty()) {
            criterios.add(
                Criteria.where("localizacao.bairro").in(bairros)
            );
        }

        if (status != null && !status.isEmpty()) {
            criterios.add(
                Criteria.where("statusOcorrencia").in(status)
            );
        }

        if (grausCriticidade != null && !grausCriticidade.isEmpty()) {
            criterios.add(
                Criteria.where("grauCriticidade").in(grausCriticidade)
            );
        }

        query.addCriteria(
            new Criteria().andOperator(
                criterios.toArray(new Criteria[0])
            )
        );

        return mongoTemplate.find(query, Ocorrencia.class);
    }

    @Override
    public boolean existePelaCategoriaEStatusOcorrencia(String categoriaId, List<StatusOcorrencia> statusOcorrencias) {
        return ocorrenciaRepository.existsByCategoriaIdAndStatusOcorrenciaIn(categoriaId, statusOcorrencias);
    }

    @Override
    public List<Ocorrencia> buscarOcorrenciasRegistradasNoPeriodo(Instant dataInicial, Instant dataFinal) {
            Query query = new Query();

            query.addCriteria(
                Criteria.where("dataOcorrencia")
                    .gte(dataInicial)
                    .lt(dataFinal)
            );

            query.with(
                Sort.by(Sort.Direction.DESC, "dataOcorrencia")
            );

         return mongoTemplate.find(query, Ocorrencia.class);
    }

    @Override
    public List<Ocorrencia> buscarOcorrenciasCriticas(Instant dataAtual, Instant limite) {
         Query query = new Query();

        query.addCriteria(
            Criteria.where("statusOcorrencia")
                .in(
                    StatusOcorrencia.PENDENTE,
                    StatusOcorrencia.EM_ANDAMENTO
                )
        );

        query.addCriteria(
            Criteria.where("dataEstimadaSolucao")
                .lte(limite)
        );

        query.with(
            Sort.by(Sort.Direction.ASC, "dataEstimadaSolucao")
        );

        return mongoTemplate.find(query, Ocorrencia.class);
    }

    @Override
    public List<Ocorrencia> buscarOcorrenciasFinalizadasNoPeriodo(StatusOcorrencia status, Instant dataInicial,
            Instant dataFinal) {
        if (status != StatusOcorrencia.CONCLUIDO && status != StatusOcorrencia.ARQUIVADO) {
                throw new RequisicaoInvalidaException("Status informado não é um status final.");
        }

        Query query = new Query();

        query.addCriteria(
            Criteria.where("statusOcorrencia").is(status)
        );

        query.addCriteria(
            Criteria.where("historicoOcorrencias")
                .elemMatch(
                    Criteria.where("status").is(status)
                        .and("dataEnvio")
                        .gte(dataInicial)
                        .lt(dataFinal)
                )
        );

        return mongoTemplate.find(query, Ocorrencia.class);
    }

    @Override
    public List<Ocorrencia> buscarOcorrenciasParaExcluirNoDia(Instant limiteRetencao) {
            Criteria criterio = new Criteria().andOperator(
            Criteria.where("statusOcorrencia").in(
                    StatusOcorrencia.CONCLUIDO,
                    StatusOcorrencia.ARQUIVADO
            ),
            Criteria.where("dataUltimaAtualizacao").lte(limiteRetencao)
        );

        Query query = new Query(criterio);

        return mongoTemplate.find(query, Ocorrencia.class);
    }

   @Override
    public List<Ocorrencia> buscarFinalizadasAntesDe(
        Instant limite) {

        Query query = new Query(
            Criteria.where("statusOcorrencia")
                .in(
                    StatusOcorrencia.CONCLUIDO,
                    StatusOcorrencia.ARQUIVADO
                )
                .and("dataUltimaAtualizacao")
                .lt(limite)
        );

        return mongoTemplate.find(
            query,
            Ocorrencia.class
        );
    }

    @Override
    public boolean excluirFinalizadaConsolidada(
        String id,
        Instant limite
    ) {

        Query query = new Query(
            Criteria.where("_id").is(id)
                .and("statusOcorrencia")
                .in(
                    StatusOcorrencia.CONCLUIDO,
                    StatusOcorrencia.ARQUIVADO
                )
                .and("dataUltimaAtualizacao").lt(limite)
                .and("historicoConsolidado").is(true)
        );

        return mongoTemplate.remove(
            query,
            Ocorrencia.class
        ).getDeletedCount() == 1;
    }


}
