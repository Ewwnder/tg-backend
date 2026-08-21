package com.tg.avisaai.application.categoria;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import org.springframework.stereotype.Service;

import com.tg.avisaai.infrastructure.persistence.categoria.CategoriaRepositoryImpl;
import com.tg.avisaai.model.Categoria.Categoria;
import com.tg.avisaai.model.Categoria.CategoriaRepository;
import com.tg.avisaai.presentation.dto.categoria.CategoriaListagemResponse;

@Service
public class ListarCategoriaUseCase {

    
    private final CategoriaRepository categoriaRepositoryImpl;

    public ListarCategoriaUseCase(CategoriaRepository categoriaRepositoryImpl){
        this.categoriaRepositoryImpl = categoriaRepositoryImpl;
    }

    public List<CategoriaListagemResponse> listarTodasExecutar(){
        List<Categoria> lista = categoriaRepositoryImpl.buscarTodas();
        List<CategoriaListagemResponse> listaResponse = lista
        .stream()
        .map(c->converterPraResponse(c))
        .toList();
        return listaResponse;
    }

    public CategoriaListagemResponse listarUmaExecutar(String id){
        return converterPraResponse(categoriaRepositoryImpl.buscarPeloId(id));
    }

    public CategoriaListagemResponse converterPraResponse(Categoria c){
        return new CategoriaListagemResponse(
                c.getId(), 
                c.getNome(), 
                c.getDescricao(), 
                c.getDataCadastro().atZone(ZoneId.of("America/Sao_Paulo")),
                c.getDataUltimaAtualizacao().atZone(ZoneId.of("America/Sao_Paulo")),
                c.isAtiva());

    }

}
