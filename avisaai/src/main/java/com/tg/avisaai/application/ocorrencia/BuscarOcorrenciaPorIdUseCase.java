package com.tg.avisaai.application.ocorrencia;

import java.util.List;

import org.springframework.stereotype.Service;

import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaAvaliacao;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaRepository;
import com.tg.avisaai.model.Ocorrencia.TipoAvaliacao;
import com.tg.avisaai.model.Categoria.CategoriaRepository;
import com.tg.avisaai.presentation.dto.ocorrencia.OcorrenciaCompletaResponse;
import com.tg.avisaai.presentation.dto.ocorrencia.HistoricoAtualizacaoResponse;

@Service
public class BuscarOcorrenciaPorIdUseCase {

    private final OcorrenciaRepository ocorrenciaRepository;
    private final CategoriaRepository categoriaRepository;
    private final AvaliarOcorrenciaUseCase avaliarOcorrenciaUseCase;

    public BuscarOcorrenciaPorIdUseCase(
            OcorrenciaRepository ocorrenciaRepository,
            CategoriaRepository categoriaRepository,
            AvaliarOcorrenciaUseCase avaliarOcorrenciaUseCase) {

        this.ocorrenciaRepository = ocorrenciaRepository;
        this.categoriaRepository = categoriaRepository;
        this.avaliarOcorrenciaUseCase = avaliarOcorrenciaUseCase;
    }

    public OcorrenciaCompletaResponse executar(String id, String usuarioId) {

        Ocorrencia ocorrencia = ocorrenciaRepository.buscarPorId(id);

        OcorrenciaAvaliacao ocorrenciaAvaliacao =
                avaliarOcorrenciaUseCase.buscarOcorrenciaAvaliacao(usuarioId, id);

        String categoriaNome = categoriaRepository
                .buscarPeloId(ocorrencia.getCategoriaId())
                .getNome();

        return converterParaDTO(ocorrencia, ocorrenciaAvaliacao, categoriaNome);
    }

    private OcorrenciaCompletaResponse converterParaDTO(
            Ocorrencia ocorrencia,
            OcorrenciaAvaliacao ocorrenciaAvaliacao,
            String categoriaNome) {

        String tipoAvaliacao;
        Boolean jaAvaliou;

        if (ocorrenciaAvaliacao != null) {
            tipoAvaliacao = ocorrenciaAvaliacao.getTipoAvaliacao().toString();
            jaAvaliou = true;
        } else {
            tipoAvaliacao = TipoAvaliacao.NULA.toString();
            jaAvaliou = false;
        }

        List<HistoricoAtualizacaoResponse> historico = ocorrencia
                .getHistoricoOcorrencias()
                .stream()
                .map(item -> new HistoricoAtualizacaoResponse(
                        item.getStatus(),
                        item.getDescricao(),
                        item.getUrlFoto(),
                        item.getResponsavelId(),
                        item.getDataEnvio()
                ))
                .toList();

        return new OcorrenciaCompletaResponse(
                ocorrencia.getId(),
                categoriaNome,
                ocorrencia.getDescricao(),
                ocorrencia.getDataOcorrencia(),
                ocorrencia.getUrlFoto(),
                ocorrencia.getLocalizacao(),
                ocorrencia.getAvaliacoesPositivas(),
                ocorrencia.getAvaliacoesNegativas(),
                ocorrencia.getStatusOcorrencia(),
                ocorrencia.getGrauCriticidade(),
                ocorrencia.getDataEstimadaSolucao(),
                historico,
                jaAvaliou,
                tipoAvaliacao
        );
    }
}