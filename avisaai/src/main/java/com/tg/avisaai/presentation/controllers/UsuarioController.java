package com.tg.avisaai.presentation.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tg.avisaai.application.categoria.AtualizarCategoriaUseCase;
import com.tg.avisaai.application.shared.ValidarCodigoService;
import com.tg.avisaai.application.usuario.AtualizarUsuarioUseCase;
import com.tg.avisaai.application.usuario.BuscarDadosPefilUseCase;
import com.tg.avisaai.application.usuario.CadastroUsuarioUseCase;
import com.tg.avisaai.infrastructure.notifications.FireBaseSenderImplementation;
import com.tg.avisaai.infrastructure.security.SecurityUtils;
import com.tg.avisaai.presentation.dto.usuario.UsuarioAtualizarRequest;
import com.tg.avisaai.presentation.dto.usuario.UsuarioCadastroRequest;
import com.tg.avisaai.presentation.dto.usuario.UsuarioPerfilResponse;
import com.tg.avisaai.presentation.dto.usuario.ValidarCodigoReenvioRequest;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;




@RestController
@RequestMapping("usuario")
public class UsuarioController {

    private final CadastroUsuarioUseCase cadastroUsuarioUseCase;
    private final AtualizarUsuarioUseCase atualizarUsuarioUseCase;
    private final BuscarDadosPefilUseCase buscarDadosPefilUseCase;
    private final FireBaseSenderImplementation fireBaseSenderImplementation;
    private final ValidarCodigoService validarCodigoService;

    public UsuarioController(
        CadastroUsuarioUseCase cadastroUsuarioUseCase, 
        AtualizarUsuarioUseCase atualizarUsuarioUseCase,
        BuscarDadosPefilUseCase buscarDadosPefilUseCase,
        FireBaseSenderImplementation fireBaseSenderImplementation,
    ValidarCodigoService validarCodigoService){
        this.cadastroUsuarioUseCase = cadastroUsuarioUseCase;
        this.atualizarUsuarioUseCase = atualizarUsuarioUseCase;
        this.buscarDadosPefilUseCase = buscarDadosPefilUseCase;
        this.fireBaseSenderImplementation = fireBaseSenderImplementation;
        this.validarCodigoService=validarCodigoService;

    }

    @PostMapping("cadastrar")
    public ResponseEntity<String> cadastrarUsuario(@Valid @RequestBody UsuarioCadastroRequest usuarioCadastroRequest) throws Exception{
        cadastroUsuarioUseCase.executar(usuarioCadastroRequest);
        return ResponseEntity.ok("Aguarde o email de confirmação");
    }

    @PutMapping("{id}")
    public ResponseEntity<Void> atualizar(@PathVariable String id, @RequestBody UsuarioAtualizarRequest request) {
        
        atualizarUsuarioUseCase.executar(id, request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("me")
    public ResponseEntity<UsuarioPerfilResponse> verDadosDoPefil(Authentication authentication){
        return ResponseEntity.ok(buscarDadosPefilUseCase.executar(authentication));
    }
    
    @PostMapping("fcm-token")
    public ResponseEntity<String> registrarFcmToken(@RequestBody String fcmToken, Authentication authentication) {
        String userId = SecurityUtils.getUsuarioIdLogado();

        fireBaseSenderImplementation.registrarFCMToken(fcmToken, userId);

        
        return ResponseEntity.ok("Token registrado com sucesso");
    }
    
     @PostMapping("reenviar-codigo")
    public ResponseEntity <String> reenviarCodigo(@RequestBody @Valid ValidarCodigoReenvioRequest validarCodigoReenvioRequest) {
        
        validarCodigoService.gerarCodigoVerificacao(validarCodigoReenvioRequest.email());
        return ResponseEntity.ok("Um novo código foi reenviado no e-mail informado");
    }

    
    
}
