package com.tg.avisaai.presentation.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tg.avisaai.application.auth.EsqueciASenhaUseCase;
import com.tg.avisaai.application.auth.JwtRefreshService;
import com.tg.avisaai.application.auth.JwtService;
import com.tg.avisaai.application.auth.RealizarLoginUseCase;
import com.tg.avisaai.presentation.dto.auth.AuthLoginRequest;
import com.tg.avisaai.presentation.dto.auth.AuthResponse;

import io.jsonwebtoken.Jwt;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.MediaType;

import jakarta.validation.Valid;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.tg.avisaai.presentation.dto.auth.AuthEsqueciASenhaRequest;


@Tag(name="Autenticação", description = "Endpoints relacionados a autenticação e autorização")
@RestController
@RequestMapping("auth")
public class AuthController {

    private final RealizarLoginUseCase realizarLoginUseCase;
    private final JwtService jwtService;
    private final JwtRefreshService jwtRefreshService;
    private final EsqueciASenhaUseCase esqueciASenhaUseCase;

    public AuthController(RealizarLoginUseCase realizarLoginUseCase,
        JwtRefreshService jwtRefreshService,
        JwtService jwtService,
        EsqueciASenhaUseCase esqueciASenhaUseCase
    ) {
        this.realizarLoginUseCase = realizarLoginUseCase;
        this.jwtRefreshService = jwtRefreshService;
        this.jwtService = jwtService;
        this.esqueciASenhaUseCase = esqueciASenhaUseCase;
    }

    @Operation(summary = "Endpoint de login", description = """
    Este endpoint recebe o login (e-mail ou cpf) e senha, verifica se os dados
    batem e autentica o usuário retornando um token JWT""")
    @ApiResponses(value={
        @ApiResponse(responseCode = "200", description = "Usuário autenticado com sucesso", content = @Content(
            mediaType = MediaType.APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = AuthResponse.class)
        )),
        @ApiResponse(responseCode = "400", description = "Credenciais inválidas ou e-mail ainda não verificado")
    })
    @PostMapping("login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthLoginRequest authRequest) {
        AuthResponse response = realizarLoginUseCase.executar(authRequest);
        return ResponseEntity.ok(response);
    }

    @PostMapping("refresh")
    public ResponseEntity<?> refreshToken(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");
        boolean expirado = jwtRefreshService.verificarExpiracao(refreshToken);
        if(expirado){
            return ResponseEntity.badRequest().body("Refresh token expirado! Faça o login novamente.");
        }
        String newJwt = jwtService.renovarAccessToken(refreshToken);
        return ResponseEntity.ok(Map.of("accessToken", newJwt));
        
    }

    @PostMapping ("esqueci-a-senha")
    public ResponseEntity<String> esqueciASenha(@RequestBody AuthEsqueciASenhaRequest request){
        
        esqueciASenhaUseCase.executar(request);
        return ResponseEntity.ok("Caso você tenha um usuário cadastrado, será enviado um e-mail contendo o acesso para redefinição da senha");
        
    }
    
    
}
