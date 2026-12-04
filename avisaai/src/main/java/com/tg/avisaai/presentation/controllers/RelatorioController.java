package com.tg.avisaai.presentation.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tg.avisaai.presentation.dto.relatorio.RelatorioManualRequest;
import com.tg.avisaai.application.relatorio.GerarRelatorioUseCase;

import jakarta.validation.Valid;

@RestController
@RequestMapping("relatorio")
public class RelatorioController {

    private final GerarRelatorioUseCase gerarRelatorioUseCase;
    public RelatorioController(GerarRelatorioUseCase gerarRelatorioUseCase){
        this.gerarRelatorioUseCase = gerarRelatorioUseCase;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> gerarRelatorioManual(@RequestBody @Valid RelatorioManualRequest request){
        gerarRelatorioUseCase.gerarManual(request);
        return ResponseEntity.ok("Relatório sendo gerado, verifique o e-mail cadastrado");
    }
}
