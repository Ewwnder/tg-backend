package com.tg.avisaai.presentation.controllers;

import com.tg.avisaai.infrastructure.geolocalizacao.GeoapifyEnderecoService;
import com.tg.avisaai.infrastructure.geolocalizacao.GeoapifyEnderecoService.AutocompleteResponse;
import com.tg.avisaai.infrastructure.geolocalizacao.GeoapifyEnderecoService.DetalhesResponse;
import com.tg.avisaai.presentation.dto.localizacao.LocalizacaoRequest;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/enderecos")
public class EnderecoController {
    private final GeoapifyEnderecoService service;
    public EnderecoController(GeoapifyEnderecoService service) { this.service = service; }
    public record AutocompleteRequest(String texto, String sessao) {}
    public record DetalhesRequest(String placeId, String sessao) {}

    @PostMapping("/autocomplete")
    public AutocompleteResponse autocomplete(@RequestBody AutocompleteRequest request) {
        return service.buscar(request.texto(), request.sessao());
    }
    @PostMapping("/detalhes")
    public DetalhesResponse detalhes(@RequestBody DetalhesRequest request) {
        return service.detalhes(request.placeId(), request.sessao());
    }

    @PostMapping("/reverso")
    public DetalhesResponse reverso(
        @Valid @RequestBody LocalizacaoRequest request
    ) {
        return service.reverso(
            request.latitude(),
            request.longitude()
        );
    }
}
