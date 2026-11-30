package com.tg.avisaai.application.ocorrencia;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaRepository;
import com.tg.avisaai.application.exceptions.NotFoundException;
import com.tg.avisaai.model.Categoria.Categoria;
import com.tg.avisaai.model.Categoria.CategoriaRepository;
import com.tg.avisaai.presentation.dto.ocorrencia.OcorrenciaProximasSugestaoResponse;
import com.tg.avisaai.presentation.dto.ocorrencia.OcorrenciaResumidaResponse;
import com.tg.avisaai.presentation.dto.ocorrencia.OcorrenciasProximasRequest;

@Service
public class BuscarOcorrenciasProximasUseCase {

    private final OcorrenciaRepository ocorrenciaRepository;
    private final CategoriaRepository categoriaRepository;
    private static final double RAIO_METROS = 3000.0;
    private static final double RAIO_TERRA_METROS = 6371000.0;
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

    
    public List<OcorrenciaProximasSugestaoResponse> executarSugestao(OcorrenciasProximasRequest request){

        Categoria categoria = categoriaRepository.buscarPeloId(request.categoriaId());

        if (categoria==null) {
            throw new NotFoundException("Categoria não encontrada.");
        }

        String categoriaNome = categoria.getNome();

        List<Ocorrencia> ocorrencias =
            ocorrenciaRepository.buscarPorLocalizacaoProximaSugestao(
                request.latitude(),
                request.longitude(),
                request.categoriaId(),
                RAIO_METROS
            );

        return ocorrencias.stream()
            .map(ocorrencia -> {

                double latitudeOcorrencia =
                    ocorrencia.getGeoLocalizacao().getY();

                double longitudeOcorrencia =
                    ocorrencia.getGeoLocalizacao().getX();

                double distancia = calculoHaversine(
                    request.latitude(),
                    request.longitude(),
                    latitudeOcorrencia,
                    longitudeOcorrencia
                );

                String endereco = String.format(
                    "%s, %s, %s - %s",
                    ocorrencia.getLocalizacao().getLogradouro(),
                    ocorrencia.getLocalizacao().getBairro(),
                    ocorrencia.getLocalizacao().getCidade(),
                    ocorrencia.getLocalizacao().getEstado()
                );

                return new OcorrenciaProximasSugestaoResponse(
                    ocorrencia.getId(),
                    categoriaNome,
                    ocorrencia.getDescricao(),
                    endereco,
                    formatarDistancia(distancia),
                    ocorrencia.getStatusOcorrencia()
                );

            })
            .toList();
    }

    //https://www.igismap.com/haversine-formula-calculate-geographic-distance-earth/
     private double calculoHaversine(
        double latitude1,
        double longitude1,
        double latitude2,
        double longitude2
    ) {

        double lat1 = Math.toRadians(latitude1);
        double lat2 = Math.toRadians(latitude2);

        double diferencaLat = Math.toRadians(latitude2 - latitude1);
        double diferencaLon = Math.toRadians(longitude2 - longitude1);

        double a = Math.sin(diferencaLat / 2) *
                   Math.sin(diferencaLat / 2) +
                   Math.cos(lat1) *
                   Math.cos(lat2) *
                   Math.sin(diferencaLon / 2) *
                   Math.sin(diferencaLon / 2);

        double c = 2 * Math.atan2(
            Math.sqrt(a),
            Math.sqrt(1 - a)
        );

        return RAIO_TERRA_METROS * c;
    }

     private String formatarDistancia(double distanciaMetros) {

        if (distanciaMetros > 1000) {
            return String.format(
                Locale.forLanguageTag("pt-BR"),
                "%.2f km",
                distanciaMetros / 1000.0
            );
        }

        return Math.round(distanciaMetros) + " m";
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