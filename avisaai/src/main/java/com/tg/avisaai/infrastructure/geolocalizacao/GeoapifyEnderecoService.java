package com.tg.avisaai.infrastructure.geolocalizacao;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import com.tg.avisaai.application.exceptions.ExternalResourceException;

import jakarta.validation.constraints.NotNull;
@Service
public class GeoapifyEnderecoService {
    private static final Logger logger = LoggerFactory.getLogger(GeoapifyEnderecoService.class);
    private final RestClient client;
    private final String apiKey;

    public GeoapifyEnderecoService(@Value("${geoapify.api-key}") String apiKey) {
        if (apiKey == null || apiKey.isBlank()) throw new ExternalResourceException("GEOAPIFY_API_KEY ausente");
        this.apiKey = apiKey.trim();
        var factory = new JdkClientHttpRequestFactory(HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5)).build());
        factory.setReadTimeout(Duration.ofSeconds(10));
        this.client = RestClient.builder().baseUrl("https://api.geoapify.com")
            .requestFactory(factory).build();
    }

    public record Sugestao(String placeId, String texto, String principal, String secundario) {}
    public record AutocompleteResponse(String sessao, List<Sugestao> sugestoes) {}
    public record DetalhesResponse(double latitude, double longitude, String logradouro,
                                   String bairro, String cidade, String estado) {}

    public AutocompleteResponse buscar(String texto, String sessao) {
        if (texto == null || texto.trim().length() < 3 || texto.length() > 200)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe um endereço válido.");
        // Mantém o contrato do front-end; Geoapify não utiliza esse token para cobrança.
        String token = sessao == null || sessao.isBlank() ? UUID.randomUUID().toString() : sessao;
        if (token.length() > 100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sessão inválida.");
       final String consulta = texto.trim().matches("(?is).*\\bitu\\b.*")
            ? texto.trim()
            : texto.trim() + ", Itu, SP";
        try {
            Map<?, ?> resposta = client.get().uri(b -> b.path("/v1/geocode/autocomplete")
                .queryParam("text", "{texto}").queryParam("lang", "pt")
                .queryParam("filter", "countrycode:br").queryParam("bias", "proximity:-47.30,-23.29")
                .queryParam("limit", 5).queryParam("format", "geojson")
                .queryParam("apiKey", "{key}").build(consulta, apiKey))
                .retrieve().body(Map.class);
            List<Sugestao> sugestoes = new ArrayList<>();
            for (Object item : lista(mapa(resposta).get("features"))) {
                var p = mapa(mapa(item).get("properties"));
                String id = texto(p.get("place_id"));
                String endereco = texto(p.get("formatted"));
                if (id.isBlank() || endereco.isBlank()) continue;
                sugestoes.add(new Sugestao(id, endereco,
                    primeiro(p, "address_line1", "formatted"), texto(p.get("address_line2"))));
            }
            return new AutocompleteResponse(token, sugestoes);
        } catch (RestClientException ex) {
            throw falha("autocomplete", ex);
        }
    }

    public DetalhesResponse detalhes(String placeId, String sessao) {
        if (placeId == null || !placeId.matches("[A-Za-z0-9_-]{1,2048}"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Identificador de endereço inválido.");
        try {
            Map<?, ?> resposta = client.get().uri(b -> b.path("/v2/place-details")
                .queryParam("id", "{id}").queryParam("lang", "pt")
                .queryParam("apiKey", "{key}").build(placeId, apiKey))
                .retrieve().body(Map.class);
            for (Object item : lista(mapa(resposta).get("features"))) {
                var p = mapa(mapa(item).get("properties"));
                if (!"details".equals(p.get("feature_type"))) continue;
                if (!(p.get("lat") instanceof Number lat) || !(p.get("lon") instanceof Number lon)) continue;
                double latitude = lat.doubleValue(), longitude = lon.doubleValue();
                if (!Double.isFinite(latitude) || !Double.isFinite(longitude)
                    || Math.abs(latitude) > 90 || Math.abs(longitude) > 180) continue;
                String rua = texto(p.get("street"));
                String numero = texto(p.get("housenumber"));
                String logradouro = rua.isBlank() || numero.isBlank() ? rua : rua + ", " + numero;
                return new DetalhesResponse(latitude, longitude, logradouro,
                    primeiro(p, "suburb", "district", "neighbourhood"),
                    primeiro(p, "city", "town", "village", "municipality"),
                    primeiro(p, "state_code", "state"));
            }
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Endereço sem detalhes ou coordenadas disponíveis.");
        } catch (RestClientException ex) {
            throw falha("detalhes", ex);
        }
    }

    private static ResponseStatusException falha(String operacao, RestClientException ex) {
        // Não registra a URL nem a exceção completa: a chave está na query string.
        if (ex instanceof RestClientResponseException http) {
            logger.warn("Geoapify {}: HTTP {}", operacao, http.getStatusCode().value());
            if (http.getStatusCode().value() == 429)
                return new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Limite de consultas de endereço atingido. Tente novamente mais tarde.");
        } else {
            logger.warn("Geoapify {}: {}", operacao, ex.getClass().getSimpleName());
        }
        return new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Não foi possível consultar endereços no Geoapify.");
    }
    private static Map<?, ?> mapa(Object v) { return v instanceof Map<?, ?> m ? m : Map.of(); }
    private static List<?> lista(Object v) { return v instanceof List<?> l ? l : List.of(); }
    private static String texto(Object v) { return v instanceof String s ? s.trim() : ""; }
    private static String primeiro(Map<?, ?> m, String... campos) {
        for (String campo : campos) {
            String valor = texto(m.get(campo));
            if (!valor.isBlank()) return valor;
        }
        return "";
    }

    public DetalhesResponse reverso(String latitude, String longitude) {

        double lat;
        double lon;

        try {
            lat = Double.parseDouble(latitude);
            lon = Double.parseDouble(longitude);
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Coordenadas inválidas."
            );
        }

        if (!Double.isFinite(lat) ||
            !Double.isFinite(lon) ||
            Math.abs(lat) > 90 ||
            Math.abs(lon) > 180) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Coordenadas fora dos limites permitidos."
            );
        }

        Map<?, ?> resposta;

        try {
            resposta = client.get()
                .uri(
                    "https://api.geoapify.com/v1/geocode/reverse" +
                    "?lat={lat}&lon={lon}&format=json" +
                    "&lang=pt&limit=1&apiKey={apiKey}",
                    lat,
                    lon,
                    apiKey
                )
                .retrieve()
                .body(Map.class);

        } catch (RestClientException e) {
            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "Não foi possível consultar o serviço de endereços."
            );
        }

        if (resposta == null ||
            !(resposta.get("results") instanceof List<?> resultados) ||
            resultados.isEmpty() ||
            !(resultados.get(0) instanceof Map<?, ?> endereco)) {

            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Nenhum endereço encontrado para essas coordenadas."
            );
        }

        String logradouro = primeiroCampoPreenchido(
            endereco,
            "street"
        );

        String bairro = primeiroCampoPreenchido(
            endereco,
            "suburb",
            "neighbourhood",
            "district"
        );

        String cidade = primeiroCampoPreenchido(
            endereco,
            "city"
        );

        String estado = primeiroCampoPreenchido(
            endereco,
            "state"
        );

        return new DetalhesResponse(
            lat,
            lon,
            logradouro,
            bairro,
            cidade,
            estado
        );
    }

    private String primeiroCampoPreenchido(
        Map<?, ?> endereco,
        String... campos
    ) {
        for (String campo : campos) {

            Object valor = endereco.get(campo);

            if (valor instanceof String texto && !texto.isBlank()) {
                return texto.trim();
            }
        }

        return "";
    }
}
