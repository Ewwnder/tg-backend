package com.tg.avisaai.application.shared;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tg.avisaai.application.exceptions.ExternalResourceException;
import com.tg.avisaai.presentation.dto.localizacao.LocalizacaoResponse;

@Service 
public class LocalizationService {

    private final RestTemplate restTemplate = new RestTemplate();
    private String urlNominatim = "https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=%s&lon=%s&layer=address"; 
    private final ObjectMapper objectMapper = new ObjectMapper(); 

    public LocalizacaoResponse buscarLogradouroPorCoordenadas(String longitude, String latitude) throws Exception{
        String url = String.format(urlNominatim, latitude, longitude);

        try{
           HttpHeaders headers = new HttpHeaders();
           headers.set("User-Agent", "avisaai_backend");
           
           HttpEntity<String> entity = new HttpEntity<>(headers);
           ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
          

           String logradouro="", estado="", cidade="", bairro="", longi="", lat="";
           JsonNode root = objectMapper.readTree(response.getBody());
           if(root==null){
                throw new Exception();
           }

           if(root.has("address")){
                JsonNode address = root.get("address");
                logradouro = address.has("road")? address.get("road").asText() : "Logradouro não encontrado";
                estado = address.has("state")? address.get("state").asText() : "Estado não encontrado";
                cidade = address.has("city")? address.get("city").asText() : "Cidade não encontrada";
                bairro = address.has("suburb")? address.get("suburb").asText() : "Bairro não encontrado";
                longi = root.has("lon")? root.get("lon").asText() : "Longitude não encontrada";
                lat = root.has("lat")? root.get("lat").asText() : "Latitude não encontrada";
           }
          

           return new LocalizacaoResponse(longi, lat, logradouro, bairro, cidade, estado);
        } catch(Exception e){
            throw new ExternalResourceException("Algum erro ocorreu ao buscar os dados da coordenada informada usando a API do OpenStreetMap: " +e.getMessage()); 
        }
    }
      



}
