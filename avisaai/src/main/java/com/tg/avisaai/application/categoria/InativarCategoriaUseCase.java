package com.tg.avisaai.application.categoria;

import org.springframework.stereotype.Service;

import com.tg.avisaai.infrastructure.persistence.categoria.CategoriaRepositoryImpl;
import com.tg.avisaai.model.Categoria.Categoria;

@Service
public class InativarCategoriaUseCase {

    
    private final CategoriaRepositoryImpl categoriaRepositoryImpl;

    public InativarCategoriaUseCase(CategoriaRepositoryImpl categoriaRepositoryImpl){
        this.categoriaRepositoryImpl = categoriaRepositoryImpl;
    }

    public void executar(String id){
        Categoria categoria = categoriaRepositoryImpl.buscarPeloId(id);
        categoriaRepositoryImpl.inativar(categoria);
       
    }

}
