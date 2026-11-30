package com.tg.avisaai.infrastructure.persistence.categoria;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;


import org.springframework.stereotype.Repository;

import com.tg.avisaai.application.exceptions.BusinessException;
import com.tg.avisaai.application.exceptions.NotFoundException;
import com.tg.avisaai.model.Categoria.Categoria;
import com.tg.avisaai.model.Categoria.CategoriaRepository;
import com.tg.avisaai.model.Ocorrencia.StatusOcorrencia;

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
        categoria.setDataUltimaAtualizacao(Instant.now());
        repoMongo.save(categoria);
    }

    @Override
    public void atualizarStatus(Categoria categoria) {
        boolean existeImpeditivos = existePelaCategoriaEStatusOcorrencia(categoria.getId(), List.of(StatusOcorrencia.PENDENTE, StatusOcorrencia.EM_ANDAMENTO));


        if(categoria.isAtiva()){
            if(existeImpeditivos){
                throw new BusinessException("Não é possível inativar a categoria, pois ainda existem ocorrências com status PENDENTE ou EM ANDAMENTO");
            }
            categoria.inativar();
        }else{
            categoria.ativar();
        }
        
        atualizar(categoria);
        
    }

    @Override
    public boolean buscarPeloNome(String nome) {
        return repoMongo.exitsByNome(nome);
    }

    @Override
    public Categoria buscarPeloId(String id) {
       return repoMongo.findById(id).orElseThrow(()->new NotFoundException("Categoria de id: " + id + " não existe"));
    }

    @Override
    public List<Categoria> buscarTodas() {
        return repoMongo.findAll();
    }

    @Override
    public List<Categoria> buscarPorIds(List<String> ids) {
       return repoMongo.findAllByIdIn(ids)
            .stream()
            .toList();

}

    @Override
    public boolean existePelaCategoriaEStatusOcorrencia(String categoriaId, List<StatusOcorrencia> statusOcorrencias) {
        return repoMongo.existsByCategoriaIdAndStatusOcorrenciaIn(categoriaId, statusOcorrencias);
    }
}