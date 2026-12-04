package com.tg.avisaai.application.categoria;

import java.util.List;

import org.springframework.stereotype.Service;

import com.tg.avisaai.application.exceptions.NotAuthenticatedException;
import com.tg.avisaai.model.Categoria.Categoria;
import com.tg.avisaai.model.Categoria.CategoriaRepository;
import com.tg.avisaai.presentation.dto.categoria.CategoriaListagemResponse;

@Service
public class BuscarCategoriasAdminUseCase {

    private final CategoriaRepository categoriaRepository;

    public BuscarCategoriasAdminUseCase(
            CategoriaRepository categoriaRepository) {

        this.categoriaRepository = categoriaRepository;
    }

    public List<CategoriaListagemResponse> executar(
            String busca,
            boolean cadastradasPorMim,
            String adminId) {

        if (adminId == null || adminId.isBlank()) {

            throw new NotAuthenticatedException(
                "Administrador não autenticado."
            );
        }

        String filtroBusca =
            busca == null || busca.isBlank()
                ? null
                : busca.trim();

        String filtroAdmin =
            cadastradasPorMim
                ? adminId
                : null;

        List<Categoria> categorias =
            categoriaRepository.buscarComFiltros(
                filtroBusca,
                filtroAdmin
            );

        return categorias.stream()
            .map(this::converterParaResponse)
            .toList();
    }

    private CategoriaListagemResponse converterParaResponse(
            Categoria categoria) {

        return new CategoriaListagemResponse(
            categoria.getId(),
            categoria.getNome(),
            categoria.getDescricao(),
            categoria.getDataCadastro(),
            categoria.getDataUltimaAtualizacao(),
            categoria.isAtiva()
        );
    }
}