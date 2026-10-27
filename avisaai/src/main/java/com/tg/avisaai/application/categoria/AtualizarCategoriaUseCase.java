package com.tg.avisaai.application.categoria;

import java.time.Instant;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.tg.avisaai.application.exceptions.BusinessException;
import com.tg.avisaai.application.exceptions.DomainException;
import com.tg.avisaai.infrastructure.persistence.categoria.CategoriaRepositoryImpl;
import com.tg.avisaai.model.Categoria.Categoria;
import com.tg.avisaai.model.Categoria.CategoriaRepository;
import com.tg.avisaai.presentation.dto.categoria.CategoriaCadastroRequest;

@Service
public class AtualizarCategoriaUseCase {


 private final CategoriaRepository categoriaRepositoryImpl;

    public AtualizarCategoriaUseCase(CategoriaRepository categoriaRepositoryImpl){
        this.categoriaRepositoryImpl = categoriaRepositoryImpl;
      
    }

    public void executar(String id, CategoriaCadastroRequest request){
         if(categoriaRepositoryImpl.buscarPeloNome(request.nome())){
            throw new BusinessException("Não foi possível atualizar categoria, pois já existe uma categoria com o nome desejado");
        }
        Categoria categoriaAtual = categoriaRepositoryImpl.buscarPeloId(id);
       
        categoriaAtual.setNome(request.nome());
        categoriaAtual.setDescricao(request.descricao());
        categoriaAtual.setDataUltimaAtualizacao(Instant.now());
        categoriaRepositoryImpl.atualizar(categoriaAtual);
    }


}
