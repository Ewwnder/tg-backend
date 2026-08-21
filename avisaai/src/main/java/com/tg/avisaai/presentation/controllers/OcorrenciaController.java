package com.tg.avisaai.presentation.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RequestMapping("ocorrencia")
@RestController
public class OcorrenciaController {


    @PostMapping()
    public ResponseEntity<?> registrarOcorrencia(@RequestPart("ocorrencia") CriarOcorrenciaRequest dadosRequest, @RequestPart(value="foto", required = false) MultipartFile foto ) {
        //TODO: process POST request
        
        return entity;
    }
    

}
