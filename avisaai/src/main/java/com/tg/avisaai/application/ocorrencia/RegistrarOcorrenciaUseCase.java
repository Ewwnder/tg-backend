
package com.tg.avisaai.application.ocorrencia;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.stereotype.Service;

import com.tg.avisaai.application.exceptions.BusinessException;
import com.tg.avisaai.infrastructure.notifications.FireBaseSenderImplementation;
import com.tg.avisaai.infrastructure.security.SecurityUtils;
import com.tg.avisaai.model.Categoria.Categoria;
import com.tg.avisaai.model.Categoria.CategoriaRepository;
import com.tg.avisaai.model.Ocorrencia.GrauCriticidade;
import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaRepository;
import com.tg.avisaai.model.Ocorrencia.StatusOcorrencia;
import com.tg.avisaai.model.Ocorrencia.historico.HistoricoOcorrencia;
import com.tg.avisaai.model.valueobjects.Localizacao;
import com.tg.avisaai.presentation.dto.ocorrencia.OcorrenciaCriarRequest;

@Service
public class RegistrarOcorrenciaUseCase {

    private final OcorrenciaRepository ocorrenciaRepository;
    private final FireBaseSenderImplementation fireBaseSenderImplementation;
    private final CategoriaRepository categoriaRepository;
    public RegistrarOcorrenciaUseCase(
        OcorrenciaRepository ocorrenciaRepository,
        FireBaseSenderImplementation fireBaseSenderImplementation,
        CategoriaRepository categoriaRepository
    ) {
        this.ocorrenciaRepository = ocorrenciaRepository;
        this.fireBaseSenderImplementation = fireBaseSenderImplementation;
        this.categoriaRepository = categoriaRepository;
    }

    public void executar(OcorrenciaCriarRequest request, String urlFoto) {

        String userId = SecurityUtils.getUsuarioIdLogado();

        Instant dataOcorrencia = Instant.now();

        GrauCriticidade grauCriticidade = GrauCriticidade.BAIXA;

        Instant dataEstimadaSolucao = dataOcorrencia.plus(
            grauCriticidade.getPrazoDias(),
            ChronoUnit.DAYS
        );

        GeoJsonPoint point = new GeoJsonPoint(
            request.longitude(),
            request.latitude()
        );

        Localizacao localizacao = new Localizacao(
            request.longitude(),
            request.latitude(),
            request.logradouro(),
            request.bairro(),
            request.cidade(),
            request.estado()
        );

        HistoricoOcorrencia historicoInicial = new HistoricoOcorrencia(
            userId,
            "Ocorrência criada: " + request.descricao(),
            StatusOcorrencia.PENDENTE,
            urlFoto
        );

        Ocorrencia ocorrencia = new Ocorrencia(
            userId,
            request.categoriaId(),
            request.descricao(),
            urlFoto,
            localizacao,
            point
        );
        Categoria c = categoriaRepository.buscarPeloId(request.categoriaId());
        if(!c.isAtiva()){
            throw new BusinessException("Não é possível usar uma categoria inativa para registrar uma ocorrência.");
        }
        ocorrencia.setDataOcorrencia(dataOcorrencia);
        ocorrencia.setGrauCriticidade(grauCriticidade);
        ocorrencia.setDataEstimadaSolucao(dataEstimadaSolucao);
        ocorrencia.setAdminResponsavelId(c.getAdminResponsavel());
        ocorrencia.setHistoricoOcorrencias(
            List.of(historicoInicial)
        );

        ocorrenciaRepository.salvar(ocorrencia);

        fireBaseSenderImplementation.inscreverEmOcorrencia(
            userId,
            ocorrencia.getId()
        );

        fireBaseSenderImplementation.notificarNovaOcorrencia(
            c.getAdminResponsavel(),
            ocorrencia.getId(),
            "Uma nova ocorrência foi atribuída a você."
        );
    }
}
