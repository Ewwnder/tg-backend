package com.tg.avisaai.presentation.controllers;

import org.springframework.http.HttpEntity;
import  org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.tg.avisaai.application.shared.LocalizationService;
import com.tg.avisaai.presentation.dto.localizacao.LocalizacaoRequest;
import com.tg.avisaai.presentation.dto.localizacao.LocalizacaoResponse;

import jakarta.validation.Valid;

@RequestMapping ("localizacao")
@RestController 
public class LocalizationController {

    private final LocalizationService localizationService;
    
    public LocalizationController(LocalizationService localizationService)
    {
        this.localizationService = localizationService;
    }

    @PostMapping  
    public ResponseEntity<LocalizacaoResponse> buscarLocalizacao(@RequestBody @Valid LocalizacaoRequest dto) throws Exception{
      
        return ResponseEntity.ok(localizationService.buscarLogradouroPorCoordenadas(dto.longitude(), dto.latitude()));

    }
}
