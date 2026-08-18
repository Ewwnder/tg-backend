package com.tg.avisaai.application.categoria;

import org.springframework.stereotype.Service;

import com.tg.avisaai.infrastructure.persistence.categoria.CategoriaRepositoryImpl;

import jakarta.websocket.server.ServerEndpoint;

@Service
public class CadastrarCategoriaUseCase {

    private final CategoriaRepositoryImpl categoriaRepositoryImpl;

    public CadastrarCategoriaUseCase(CategoriaRepositoryImpl categoriaRepositoryImpl){
        this.categoriaRepositoryImpl = categoriaRepositoryImpl;
    }

    public void executar(){

    }
}
