
package com.tg.avisaai.application.ocorrencia;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.tg.avisaai.model.Categoria.Categoria;
import com.tg.avisaai.model.Categoria.CategoriaRepository;
import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaRepository;
import com.tg.avisaai.presentation.dto.ocorrencia.OcorrenciaListagemResponse;

@Service
public class ListarOcorrenciasUseCase {

    private final OcorrenciaRepository ocorrenciaRepository;
    private final CategoriaRepository categoriaRepository;

    public ListarOcorrenciasUseCase(
        OcorrenciaRepository ocorrenciaRepository,
        CategoriaRepository categoriaRepository
    ) {
        this.ocorrenciaRepository = ocorrenciaRepository;
        this.categoriaRepository = categoriaRepository;
    }

    public Page<OcorrenciaListagemResponse> executar(
        String status,
        String categoria,
        Boolean feitosPorMim,
        Pageable pageable
    ) {

        Page<Ocorrencia> listaOcorrencias =
            ocorrenciaRepository.buscarTodasOcorrencias(
                status,
                categoria,
                feitosPorMim,
                pageable
            );

        // Extrai os IDs das categorias, sem duplicações.
        List<String> categoriaIds = listaOcorrencias
            .getContent()
            .stream()
            .map(Ocorrencia::getCategoriaId)
            .filter(id -> id != null && !id.isBlank())
            .distinct()
            .toList();

        // Busca todas as categorias em uma única consulta.
        Map<String, String> categoriasMap = categoriaIds.isEmpty()
            ? Map.of()
            : categoriaRepository.buscarPorIds(categoriaIds)
                .stream()
                .collect(Collectors.toMap(
                    Categoria::getId,
                    Categoria::getNome,
                    (nome1, nome2) -> nome1
                ));

        // Converte as ocorrências utilizando o mapa em memória.
        return listaOcorrencias.map(ocorrencia ->
            converterParaDTO(ocorrencia, categoriasMap)
        );
    }

    private OcorrenciaListagemResponse converterParaDTO(
        Ocorrencia ocorrencia,
        Map<String, String> categoriasMap
    ) {

        String categoriaNome = categoriasMap.getOrDefault(
            ocorrencia.getCategoriaId(),
            "Categoria não encontrada"
        );

        return new OcorrenciaListagemResponse(
            ocorrencia.getId(),
            categoriaNome,
            ocorrencia.getStatusOcorrencia().toString(),
            ocorrencia.getDataOcorrencia(),
            ocorrencia.getLocalizacao().getLogradouro()
        );
    }
}
