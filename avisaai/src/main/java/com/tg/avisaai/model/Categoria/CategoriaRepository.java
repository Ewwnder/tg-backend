package com.tg.avisaai.model.Categoria;

import java.util.List;

import com.tg.avisaai.model.Ocorrencia.StatusOcorrencia;

public interface CategoriaRepository {

    void cadastrar(Categoria categoria);
    void atualizar(Categoria categoria);
    void atualizarStatus(Categoria categoria);
    boolean existePeloNome(String nome);
    Categoria buscarPeloId(String id);
    List<Categoria> buscarTodas();
    List<Categoria> buscarPorIds(List<String> ids);
    List<Categoria> buscarComFiltros(String busca,String adminResponsavel);

    

}
