package com.tg.avisaai.infrastructure.persistence.categoria;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import com.tg.avisaai.application.exceptions.BusinessException;
import com.tg.avisaai.application.exceptions.NotFoundException;
import com.tg.avisaai.model.Categoria.Categoria;
import com.tg.avisaai.model.Categoria.CategoriaRepository;
import com.tg.avisaai.model.Ocorrencia.StatusOcorrencia;

@Repository
public class CategoriaRepositoryImpl implements CategoriaRepository {

    private final CategoriaRepositoryMongo repoMongo;
    private final MongoTemplate mongoTemplate;
    public CategoriaRepositoryImpl(CategoriaRepositoryMongo categoriaRepositoryMongo, MongoTemplate mongoTemplate){
        this.repoMongo = categoriaRepositoryMongo; 
        this.mongoTemplate = mongoTemplate;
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


        if(categoria.isAtiva()){
            categoria.inativar();
        }else{
            categoria.ativar();
        }
        
        atualizar(categoria);
        
    }

    @Override
    public boolean existePeloNome(String nome) {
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
public List<Categoria> buscarComFiltros(
        String busca,
        String adminResponsavel) {

    List<Criteria> filtros = new ArrayList<>();

    // Pesquisa por ID exato OU nome parcial.
    if (busca != null && !busca.isBlank()) {

        String termo = busca.trim();

        filtros.add(
            new Criteria().orOperator(

                Criteria.where("id").is(termo),

                Criteria.where("nome")
                    .regex(Pattern.quote(termo), "i")
            )
        );
    }

    // Filtra pelo administrador que cadastrou.
    if (adminResponsavel != null && !adminResponsavel.isBlank()) {

        filtros.add(
            Criteria.where("adminResponsavel")
                .is(adminResponsavel)
        );
    }

    Query query = new Query();

    if (!filtros.isEmpty()) {

        query.addCriteria(
            new Criteria().andOperator(
                filtros.toArray(new Criteria[0])
            )
        );
    }

    query.with(
        Sort.by(Sort.Direction.ASC, "nome")
    );

    return mongoTemplate.find(
        query,
        Categoria.class
    );
}

   
    
}