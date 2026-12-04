package com.tg.avisaai.infrastructure.geolocalizacao;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.net.http.HttpClient;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GooglePlacesEnderecoService {
    private final RestClient client;

public GooglePlacesEnderecoService(
        @Value("${google.places.api-key}") String apiKey) {

    System.out.println("========== GOOGLE PLACES ==========");
    System.out.println("Chave presente: " + !apiKey.isBlank());
    System.out.println("Tamanho da chave: " + apiKey.length());
    System.out.println("Últimos caracteres: " +
        (apiKey.length() >= 6
            ? apiKey.substring(apiKey.length() - 6)
            : "Chave inválida"));
    System.out.println("===================================");

    var factory = new JdkClientHttpRequestFactory(
        HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build()
    );

    factory.setReadTimeout(Duration.ofSeconds(10));

    this.client = RestClient.builder()
        .baseUrl("https://places.googleapis.com/v1")
        .requestFactory(factory)
        .defaultHeader("X-Goog-Api-Key", apiKey)
        .build();
}

    public record Sugestao(String placeId, String texto, String principal, String secundario) {}
    public record AutocompleteResponse(String sessao, List<Sugestao> sugestoes) {}
    public record DetalhesResponse(double latitude, double longitude, String logradouro,
                                   String bairro, String cidade, String estado) {}

    public AutocompleteResponse buscar(String texto, String sessao) {
        if (texto == null || texto.trim().length() < 3 || texto.length() > 200)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe um endereço válido.");
        String token = sessao == null || sessao.isBlank() ? UUID.randomUUID().toString() : validarSessao(sessao);
        // Prioriza a região de Itu, sem representar uma fronteira municipal exata.
        String consulta = texto.trim();
        if (!consulta.matches("(?is).*\\bitu\\b.*")) consulta += ", Itu, SP";
        var body = Map.of("input", consulta, "languageCode", "pt-BR",
            "includedRegionCodes", List.of("br"), "regionCode", "br", "sessionToken", token,
            "locationBias", Map.of("circle", Map.of("center", Map.of("latitude", -23.29, "longitude", -47.30), "radius", 25000.0)));
        try {
            Map<?, ?> resposta = client.post().uri("/places:autocomplete")
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Goog-FieldMask", "suggestions.placePrediction.placeId,suggestions.placePrediction.text.text,suggestions.placePrediction.structuredFormat.mainText.text,suggestions.placePrediction.structuredFormat.secondaryText.text")
                .body(body).retrieve().body(Map.class);
            List<Sugestao> sugestoes = new ArrayList<>();
            for (Object item : lista(mapa(resposta).get("suggestions"))) {
                var pred = mapa(mapa(item).get("placePrediction"));
                String id = texto(pred.get("placeId"));
                if (id.isBlank()) continue;
                var formato = mapa(pred.get("structuredFormat"));
                sugestoes.add(new Sugestao(id, texto(mapa(pred.get("text")).get("text")),
                    texto(mapa(formato.get("mainText")).get("text")),
                    texto(mapa(formato.get("secondaryText")).get("text"))));
            }
            return new AutocompleteResponse(token, sugestoes);
        } catch (RestClientException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Não foi possível consultar endereços no Google Maps.");
        }
    }

    public DetalhesResponse detalhes(String placeId, String sessao) {
        if (placeId == null || !placeId.matches("[A-Za-z0-9_-]{1,512}"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Identificador de endereço inválido.");
        String token = validarSessao(sessao);
        try {
            Map<?, ?> resposta = client.get().uri(b -> b.path("/places/{id}")
                .queryParam("languageCode", "pt-BR").queryParam("regionCode", "BR")
                .queryParam("sessionToken", token).build(placeId))
                .header("X-Goog-FieldMask", "location,addressComponents")
                .retrieve().body(Map.class);
            var dados = mapa(resposta);
            var local = mapa(dados.get("location"));
            if (!(local.get("latitude") instanceof Number lat) || !(local.get("longitude") instanceof Number lon))
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Endereço sem coordenadas.");
            var componentes = lista(dados.get("addressComponents"));
            String rua = componente(componentes, false, "route");
            String numero = componente(componentes, false, "street_number");
            String logradouro = rua.isBlank() || numero.isBlank() ? rua : rua + ", " + numero;
            return new DetalhesResponse(lat.doubleValue(), lon.doubleValue(), logradouro,
                componente(componentes, false, "sublocality_level_1", "neighborhood", "sublocality"),
                componente(componentes, false, "administrative_area_level_2", "locality"),
                componente(componentes, true, "administrative_area_level_1"));
        } catch (RestClientException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Não foi possível consultar os detalhes do endereço.");
        }
    }

    private static String validarSessao(String sessao) {
        try { return UUID.fromString(sessao).toString(); }
        catch (RuntimeException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sessão de busca inválida.");
        }
    }
    private static Map<?, ?> mapa(Object v) { return v instanceof Map<?, ?> m ? m : Map.of(); }
    private static List<?> lista(Object v) { return v instanceof List<?> l ? l : List.of(); }
    private static String texto(Object v) { return v instanceof String s ? s : ""; }
    private static String componente(List<?> componentes, boolean curto, String... tipos) {
        for (String tipo : tipos) {
            for (Object item : componentes) {
                var c = mapa(item);
                if (lista(c.get("types")).contains(tipo)) {
                    String valor = texto(c.get(curto ? "shortText" : "longText"));
                    if (!valor.isBlank()) return valor;
                }
            }
        }
        return "";
    }
}
