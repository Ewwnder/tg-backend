package com.tg.avisaai.presentation.controllers;

import com.tg.avisaai.application.categoria.AtualizarCategoriaUseCase;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient.ResponseSpec;

import com.tg.avisaai.application.categoria.CadastrarCategoriaUseCase;
import com.tg.avisaai.application.categoria.AtualizarStatusCategoriaUseCase;
import com.tg.avisaai.application.categoria.ListarCategoriaUseCase;
import com.tg.avisaai.presentation.dto.categoria.CategoriaCadastroRequest;
import com.tg.avisaai.presentation.dto.categoria.CategoriaListagemResponse;
import com.tg.avisaai.presentation.dto.usuario.UsuarioAtualizarRequest;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.tg.avisaai.application.categoria.BuscarCategoriasAdminUseCase;




@RestController
@RequestMapping("categoria")
public class CategoriaController {

    private final AtualizarCategoriaUseCase atualizarCategoriaUseCase;
    private final CadastrarCategoriaUseCase cadastrarCategoriaUseCase;
    private final AtualizarStatusCategoriaUseCase inativarCategoriaUseCase;
    private final ListarCategoriaUseCase listarCategoriaUseCase;
    private final BuscarCategoriasAdminUseCase buscarCategoriasAdminUseCase;
    public CategoriaController(CadastrarCategoriaUseCase cadastrarCategoriaUseCase, BuscarCategoriasAdminUseCase buscarCategoriasAdminUseCase,AtualizarStatusCategoriaUseCase inativarCategoriaUseCase, AtualizarCategoriaUseCase atualizarCategoriaUseCase, ListarCategoriaUseCase listarCategoriaUseCase){
        this.cadastrarCategoriaUseCase = cadastrarCategoriaUseCase;
        this.inativarCategoriaUseCase = inativarCategoriaUseCase;
        this.atualizarCategoriaUseCase = atualizarCategoriaUseCase;
        this.listarCategoriaUseCase = listarCategoriaUseCase;
        this.buscarCategoriasAdminUseCase = buscarCategoriasAdminUseCase;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<String> cadastrar(@RequestBody @Valid CategoriaCadastroRequest request) {
        
        cadastrarCategoriaUseCase.executar(request);
        return ResponseEntity.ok("""
                Categoria %s cadastrada com sucesso!
                """.formatted(request.nome()));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("{id}")
    public ResponseEntity<Void> inativar(@PathVariable String id){
        inativarCategoriaUseCase.executar(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("{id}")
    public ResponseEntity<Void> atualizar(@PathVariable String id, @RequestBody CategoriaCadastroRequest request) {
        atualizarCategoriaUseCase.executar(id, request);
        return ResponseEntity.noContent().build();
    }

   
    @GetMapping
    public ResponseEntity<List<CategoriaListagemResponse>> listarTodos() {
        return ResponseEntity.ok(listarCategoriaUseCase.listarTodasExecutar());
    }

    @GetMapping("{id}")
    public ResponseEntity<CategoriaListagemResponse> buscarPorId(@PathVariable String id) {
        return ResponseEntity.ok(listarCategoriaUseCase.listarUmaExecutar(id));
    }


    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin")
    public ResponseEntity<List<CategoriaListagemResponse>> buscarAdmin(

            @RequestParam(required = false)
            String busca,

            @RequestParam(defaultValue = "false")
            boolean cadastradasPorMim,

            Authentication authentication) {

            String adminId = authentication.getName();

            return ResponseEntity.ok(
                buscarCategoriasAdminUseCase.executar(
                    busca,
                    cadastradasPorMim,
                    adminId
                )
            );
        }
}


    

