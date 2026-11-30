package com.tg.avisaai.application.categoria;

import org.springframework.stereotype.Service;

import com.tg.avisaai.application.exceptions.BusinessException;
import com.tg.avisaai.application.exceptions.DomainException;
import com.tg.avisaai.infrastructure.persistence.categoria.CategoriaRepositoryImpl;
import com.tg.avisaai.infrastructure.security.SecurityUtils;
import com.tg.avisaai.model.Categoria.Categoria;
import com.tg.avisaai.model.Categoria.CategoriaRepository;
import com.tg.avisaai.presentation.dto.categoria.CategoriaCadastroRequest;

@Service
public class CadastrarCategoriaUseCase {

    private final CategoriaRepository categoriaRepositoryImpl;
    private SecurityUtils securityUtils;
    public CadastrarCategoriaUseCase(CategoriaRepository categoriaRepositoryImpl){
        this.categoriaRepositoryImpl = categoriaRepositoryImpl;
    }

    public void executar(CategoriaCadastroRequest request){
        if(categoriaRepositoryImpl.buscarPeloNome(request.nome())){
            throw new BusinessException("Já existe categoria com esse nome, não foi possível cadastrar.");
        }
        Categoria categoria = new Categoria(request.nome(), request.descricao(), securityUtils.getUsuarioIdLogado());
        categoriaRepositoryImpl.cadastrar(categoria);
        
    }
}
