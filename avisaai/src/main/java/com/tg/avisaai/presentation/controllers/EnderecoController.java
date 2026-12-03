package com.tg.avisaai.presentation.controllers;

import com.tg.avisaai.infrastructure.geolocalizacao.GooglePlacesEnderecoService;
import com.tg.avisaai.infrastructure.geolocalizacao.GooglePlacesEnderecoService.AutocompleteResponse;
import com.tg.avisaai.infrastructure.geolocalizacao.GooglePlacesEnderecoService.DetalhesResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/enderecos")
@PreAuthorize("isAuthenticated()")
public class EnderecoController {
    private final GooglePlacesEnderecoService service;
    public EnderecoController(GooglePlacesEnderecoService service) { this.service = service; }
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
}
