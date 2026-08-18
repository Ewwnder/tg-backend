package com.tg.avisaai.presentation.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tg.avisaai.application.categoria.CadastrarCategoriaUseCase;
import com.tg.avisaai.presentation.dto.categoria.CategoriaCadastroRequest;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("categoria")
public class CategoriaController {

    private final CadastrarCategoriaUseCase cadastrarCategoriaUseCase;

    public CategoriaController(CadastrarCategoriaUseCase cadastrarCategoriaUseCase){
        this.cadastrarCategoriaUseCase = cadastrarCategoriaUseCase;
    }

    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody @Valid CategoriaCadastroRequest request) {
        
        cadastrarCategoriaUseCase.executar(request);
        return ResponseEntity.ok("""
                Categoria %s cadastrada com sucesso!
                """.formatted(request.nome()));
    }
    
}
