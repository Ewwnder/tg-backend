package com.tg.avisaai.infrastructure.persistence.categoria;

import java.time.LocalDateTime;

import org.springframework.stereotype.Repository;

import com.tg.avisaai.model.Categoria.Categoria;
import com.tg.avisaai.model.Categoria.CategoriaRepository;

@Repository
public class CategoriaRepositoryImpl implements CategoriaRepository {

    private final CategoriaRepositoryMongo repoMongo;

    public CategoriaRepositoryImpl(CategoriaRepositoryMongo categoriaRepositoryMongo){
        this.repoMongo = categoriaRepositoryMongo; 
    }

    @Override
    public void cadastrar(Categoria categoria) {
        repoMongo.save(categoria);
    }

    @Override
    public void atualizar(Categoria categoria) {
        categoria.setDataUltimaAtualizacao(LocalDateTime.now());
        repoMongo.save(categoria);
    }

    @Override
    public void excluir(Categoria categoria) {
        if(categoria.isAtiva()){
            categoria.inativarOuAtivar();
        }
        atualizar(categoria);
        
    }

    @Override
    public boolean buscarPeloNome(String nome) {
        return repoMongo.exitsByNome(nome);
    }

}
