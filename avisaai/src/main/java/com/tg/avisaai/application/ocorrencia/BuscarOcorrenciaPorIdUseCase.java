package com.tg.avisaai.application.ocorrencia;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaRepository;
import com.tg.avisaai.model.Ocorrencia.avaliacao.OcorrenciaAvaliacao;
import com.tg.avisaai.model.Ocorrencia.avaliacao.TipoAvaliacao;
import com.tg.avisaai.model.Ocorrencia.historico.HistoricoOcorrencia;
import com.tg.avisaai.model.Usuario.Usuario;
import com.tg.avisaai.model.Usuario.UsuarioRepository;
import com.tg.avisaai.model.Categoria.CategoriaRepository;
import com.tg.avisaai.presentation.dto.ocorrencia.OcorrenciaCompletaResponse;
import com.tg.avisaai.presentation.dto.ocorrencia.HistoricoAtualizacaoResponse;

@Service
public class BuscarOcorrenciaPorIdUseCase {

    private final OcorrenciaRepository ocorrenciaRepository;
    private final CategoriaRepository categoriaRepository;
    private final AvaliarOcorrenciaUseCase avaliarOcorrenciaUseCase;
    private final UsuarioRepository usuarioRepository;

    public BuscarOcorrenciaPorIdUseCase(
            OcorrenciaRepository ocorrenciaRepository,
            CategoriaRepository categoriaRepository,
            AvaliarOcorrenciaUseCase avaliarOcorrenciaUseCase,
        UsuarioRepository usuarioRepository) {

        this.ocorrenciaRepository = ocorrenciaRepository;
        this.categoriaRepository = categoriaRepository;
        this.avaliarOcorrenciaUseCase = avaliarOcorrenciaUseCase;
        this.usuarioRepository = usuarioRepository;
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

    List<String> responsaveisIds = ocorrencia.getHistoricoOcorrencias()
            .stream()
            .map(HistoricoOcorrencia::getResponsavelId)
            .filter(Objects::nonNull)
            .distinct()
            .toList();

        Map<String, String> nomesResponsaveis = usuarioRepository.buscarPelosIds(responsaveisIds)
                .stream()
                .collect(Collectors.toMap(
                        Usuario::getId,
                        Usuario::getNome
                ));


      List<HistoricoAtualizacaoResponse> historico = ocorrencia
        .getHistoricoOcorrencias()
        .stream()
        .sorted(Comparator.comparing(
                HistoricoOcorrencia::getDataEnvio,
                Comparator.nullsLast(Comparator.naturalOrder())
        ))
        .map(item -> new HistoricoAtualizacaoResponse(
                item.getStatus(),
                item.getDescricao(),
                item.getUrlFoto(),
                nomesResponsaveis.getOrDefault(
                        item.getResponsavelId(),
                        "Usuário não identificado"
                ),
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