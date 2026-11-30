package com.tg.avisaai.application.categoria;

import java.util.List;

import org.springframework.stereotype.Service;

import com.tg.avisaai.application.exceptions.BusinessException;
import com.tg.avisaai.application.exceptions.DomainException;
import com.tg.avisaai.infrastructure.persistence.categoria.CategoriaRepositoryImpl;
import com.tg.avisaai.model.Categoria.Categoria;
import com.tg.avisaai.model.Categoria.CategoriaRepository;
import com.tg.avisaai.model.Ocorrencia.Ocorrencia;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaRepository;
import com.tg.avisaai.model.Ocorrencia.StatusOcorrencia;

@Service
public class AtualizarStatusCategoriaUseCase {

    
    private final CategoriaRepository categoriaRepositoryImpl;
    private final OcorrenciaRepository ocorrenciaRepository;

    public AtualizarStatusCategoriaUseCase(CategoriaRepository categoriaRepositoryImpl, OcorrenciaRepository ocorrenciaRepository){
        this.categoriaRepositoryImpl = categoriaRepositoryImpl;
        this.ocorrenciaRepository = ocorrenciaRepository;
    }

    public void executar(String id){
        Categoria categoria = categoriaRepositoryImpl.buscarPeloId(id);
        
        categoriaRepositoryImpl.atualizarStatus(categoria);
       
    }

}
