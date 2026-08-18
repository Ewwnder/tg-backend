package com.tg.avisaai.model.Categoria;

public interface CategoriaRepository {

    void cadastrar(Categoria categoria);
    void atualizar(Categoria categoria);
    void inativar(Categoria categoria);
    boolean buscarPeloNome(String nome);
    Categoria buscarPeloId(String id);

}
