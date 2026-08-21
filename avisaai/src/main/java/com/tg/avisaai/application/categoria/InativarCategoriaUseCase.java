package com.tg.avisaai.application.categoria;

import org.springframework.stereotype.Service;

import com.tg.avisaai.infrastructure.persistence.categoria.CategoriaRepositoryImpl;
import com.tg.avisaai.model.Categoria.Categoria;
import com.tg.avisaai.model.Categoria.CategoriaRepository;

@Service
public class InativarCategoriaUseCase {

    
    private final CategoriaRepository categoriaRepositoryImpl;

    public InativarCategoriaUseCase(CategoriaRepository categoriaRepositoryImpl){
        this.categoriaRepositoryImpl = categoriaRepositoryImpl;
    }

    public void executar(String id){
        Categoria categoria = categoriaRepositoryImpl.buscarPeloId(id);
        categoriaRepositoryImpl.inativar(categoria);
       
    }

}
