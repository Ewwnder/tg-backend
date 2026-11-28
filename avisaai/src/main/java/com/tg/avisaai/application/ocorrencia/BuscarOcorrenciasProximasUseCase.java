package com.tg.avisaai.application.ocorrencia;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaRepository;
import com.tg.avisaai.model.Categoria.Categoria;
import com.tg.avisaai.model.Categoria.CategoriaRepository;
import com.tg.avisaai.presentation.dto.ocorrencia.OcorrenciaResumidaResponse;

@Service
public class BuscarOcorrenciasProximasUseCase {

    private final OcorrenciaRepository ocorrenciaRepository;
    private final CategoriaRepository categoriaRepository;

    public BuscarOcorrenciasProximasUseCase(
            OcorrenciaRepository ocorrenciaRepository,
            CategoriaRepository categoriaRepository) {

        this.ocorrenciaRepository = ocorrenciaRepository;
        this.categoriaRepository = categoriaRepository;
    }

    public List<OcorrenciaResumidaResponse> executar(
            String latitude, String longitude) {

        List<Ocorrencia> listaOcorrenciasBanco =
                ocorrenciaRepository.buscarPorLocalizacaoProxima(
                        latitude, longitude, 10);

        // Extrai os IDs das categorias sem duplicidade
        List<String> idsCategorias = listaOcorrenciasBanco.stream()
                .map(Ocorrencia::getCategoriaId)
                .filter(id -> id != null && !id.isBlank())
                .distinct()
                .toList();

        // Busca todas as categorias em uma única consulta
        Map<String, String> categoriasMap = idsCategorias.isEmpty()
                ? Map.of()
                : categoriaRepository.buscarPorIds(idsCategorias)
                    .stream()
                    .collect(Collectors.toMap(
                            Categoria::getId,
                            Categoria::getNome,
                            (nome1, nome2) -> nome1
                    ));

        // Converte as ocorrências para o DTO
        return listaOcorrenciasBanco.stream()
                .map(ocorrencia -> converterParaResponse(
                        ocorrencia, categoriasMap))
                .toList();
    }

    private OcorrenciaResumidaResponse converterParaResponse(
            Ocorrencia ocorrencia,
            Map<String, String> categoriasMap) {

        String categoriaNome = categoriasMap.getOrDefault(
                ocorrencia.getCategoriaId(),
                "Categoria não encontrada"
        );

        return new OcorrenciaResumidaResponse(
                ocorrencia.getId(),
                categoriaNome,
                ocorrencia.getLocalizacao(),
                ocorrencia.getStatusOcorrencia()
        );
    }
}