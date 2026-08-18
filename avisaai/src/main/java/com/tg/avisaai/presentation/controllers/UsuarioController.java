package com.tg.avisaai.presentation.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import com.tg.avisaai.application.usuario.CadastroUsuarioUseCase;
import com.tg.avisaai.presentation.dto.usuario.UsuarioCadastroRequest;


import jakarta.validation.Valid;


@RestController
@RequestMapping("usuario")
public class UsuarioController {

    private final CadastroUsuarioUseCase cadastroUsuarioUseCase;
 
    
    public UsuarioController(CadastroUsuarioUseCase cadastroUsuarioUseCase){
        this.cadastroUsuarioUseCase = cadastroUsuarioUseCase;

    }

    @PostMapping("cadastrar")
    public ResponseEntity<String> cadastrarUsuario(@Valid @RequestBody UsuarioCadastroRequest usuarioCadastroRequest) throws Exception{
        cadastroUsuarioUseCase.executar(usuarioCadastroRequest);
        return ResponseEntity.ok("Aguarde o email de confirmação");
    }

    
    
}
