package com.tg.avisaai.presentation.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.tg.avisaai.application.ocorrencia.RegistrarOcorrenciaUseCase;
import com.tg.avisaai.application.shared.LocalFileStorageService;
import com.tg.avisaai.presentation.dto.ocorrencia.CriarOcorrenciaRequest;

import jakarta.validation.Valid;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RequestMapping("ocorrencia")
@RestController
public class OcorrenciaController {

    private final RegistrarOcorrenciaUseCase registrarOcorrenciaUseCase;
    private final LocalFileStorageService localFileStorageService;
    public OcorrenciaController(RegistrarOcorrenciaUseCase registrarOcorrenciaUseCase, LocalFileStorageService localFileStorageService){
        this.registrarOcorrenciaUseCase = registrarOcorrenciaUseCase;
        this.localFileStorageService = localFileStorageService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> registrarOcorrencia(@Valid @RequestPart("ocorrencia") CriarOcorrenciaRequest dadosRequest, @RequestPart(value="foto", required = false) MultipartFile foto) {
        String urlFoto = localFileStorageService.salvarArquivo(foto);
        registrarOcorrenciaUseCase.executar(dadosRequest, urlFoto);
        return ResponseEntity.status(201).body("");

    }
    

}
