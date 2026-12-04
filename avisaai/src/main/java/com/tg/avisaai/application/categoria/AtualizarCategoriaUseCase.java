package com.tg.avisaai.application.categoria;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.tg.avisaai.application.exceptions.BusinessException;
import com.tg.avisaai.application.exceptions.DomainException;
import com.tg.avisaai.infrastructure.persistence.categoria.CategoriaRepositoryImpl;
import com.tg.avisaai.model.Categoria.Categoria;
import com.tg.avisaai.model.Categoria.CategoriaRepository;
import com.tg.avisaai.model.Ocorrencia.OcorrenciaRepository;
import com.tg.avisaai.model.Ocorrencia.StatusOcorrencia;
import com.tg.avisaai.presentation.dto.categoria.CategoriaCadastroRequest;

@Service
public class AtualizarCategoriaUseCase {


    private final CategoriaRepository categoriaRepositoryImpl;
    private final OcorrenciaRepository ocorrenciaRepository;
    
    public AtualizarCategoriaUseCase(CategoriaRepository categoriaRepositoryImpl, OcorrenciaRepository ocorrenciaRepository){
        this.categoriaRepositoryImpl = categoriaRepositoryImpl;
        this.ocorrenciaRepository = ocorrenciaRepository;
      
    }

    public void executar(String id, CategoriaCadastroRequest request){
         if(categoriaRepositoryImpl.existePeloNome(request.nome())){
            throw new BusinessException("Não foi possível atualizar categoria, pois já existe uma categoria com o nome desejado");
        }
        Categoria categoriaAtual = categoriaRepositoryImpl.buscarPeloId(id);
        if(categoriaAtual.isAtiva()){
            boolean existemImpeditivos = ocorrenciaRepository.existePelaCategoriaEStatusOcorrencia(id, List.of(StatusOcorrencia.EM_ANDAMENTO, StatusOcorrencia.PENDENTE));
            if(existemImpeditivos){
                throw new BusinessException("Não foi possivel atualizar categoria, existem ocorrencias PENDENTES E/OU EM ANDAMENTO com esse ID DE CATEGORIA");
            }
        }
        categoriaAtual.setNome(request.nome());
        categoriaAtual.setDescricao(request.descricao());
        categoriaAtual.setDataUltimaAtualizacao(Instant.now());
        categoriaRepositoryImpl.atualizar(categoriaAtual);
    }


}
