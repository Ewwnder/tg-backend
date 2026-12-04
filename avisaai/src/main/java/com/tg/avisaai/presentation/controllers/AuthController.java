package com.tg.avisaai.presentation.controllers;

import com.tg.avisaai.application.auth.*;
import com.tg.avisaai.presentation.dto.auth.AuthRedefinirSenhaRequest;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tg.avisaai.presentation.dto.auth.AuthLoginRequest;
import com.tg.avisaai.presentation.dto.auth.AuthLoginResponse;

import io.jsonwebtoken.Jwt;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.MediaType;

import jakarta.validation.Valid;
import software.amazon.awssdk.http.HttpStatusCode;

import java.lang.annotation.Repeatable;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.tg.avisaai.presentation.ApiError;
import com.tg.avisaai.presentation.dto.auth.AuthEsqueciASenhaRequest;


@Tag(name="Autenticação", description = "Endpoints relacionados a autenticação e autorização")
@RestController
@RequestMapping("auth")
public class AuthController {

    private final RealizarLoginUseCase realizarLoginUseCase;
    private final JwtService jwtService;
    private final JwtRefreshService jwtRefreshService;
    private final EsqueciASenhaUseCase esqueciASenhaUseCase;
    private final RedefinirASenhaUseCase redefinirASenhaUseCase;
    public AuthController(RealizarLoginUseCase realizarLoginUseCase,
        JwtRefreshService jwtRefreshService,
        JwtService jwtService,
        EsqueciASenhaUseCase esqueciASenhaUseCase,
        RedefinirASenhaUseCase redefinirASenhaUseCase
    ) {
        this.realizarLoginUseCase = realizarLoginUseCase;
        this.jwtRefreshService = jwtRefreshService;
        this.jwtService = jwtService;
        this.esqueciASenhaUseCase = esqueciASenhaUseCase;
        this.redefinirASenhaUseCase = redefinirASenhaUseCase;
    }

    @Operation(summary = "Endpoint de login", description = """
    Este endpoint recebe o login (e-mail ou cpf) e senha, verifica se os dados
    batem e autentica o usuário retornando um token JWT e um RefreshToken""")
    @ApiResponses(value={
        @ApiResponse(responseCode = "200", description = "Usuário autenticado com sucesso", content = @Content(
            mediaType = MediaType.APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = AuthLoginResponse.class)
        )),
        @ApiResponse(responseCode = "400", description = "E-mail ainda não verificado", content = @Content (
            mediaType = MediaType.APPLICATION_JSON_VALUE,
            schema = @Schema (implementation = ApiError.class),
            examples = @ExampleObject(
                value = "{\"status\": 400, \"message\": \"Usuário ainda não verificou o seu e-mail!\"}")
        )),
         @ApiResponse(responseCode = "401", description = "Senha ou login não estão corretos", content = @Content (
            mediaType = MediaType.APPLICATION_JSON_VALUE,
            schema = @Schema (implementation = ApiError.class),
            examples = @ExampleObject(
                value = "{\"status\": 401, \"message\": \"Senha ou login informado não estão corretos\"}")
        ))
    })
    @PostMapping("login")
    public ResponseEntity<AuthLoginResponse> login(@Valid @RequestBody AuthLoginRequest authRequest) {
        AuthLoginResponse response = realizarLoginUseCase.executar(authRequest);
        return ResponseEntity.ok(response);
    }

    @Operation (summary = "Endpoint para obter novo AccessToken", description = """
            Este endpoint recebe o RefreshToken que o usuário recebeu ao realizar o login e retorna um novo AccessToken JWT caso o RefreshToken ainda seja válido
            """)
    @ApiResponses(value={
        @ApiResponse (responseCode = "200", description = "AccessToken gerado com sucesso", 
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples=@ExampleObject(value = "{\"accessToken\": \"eyias...\")}"))
        ),
        @ApiResponse (responseCode = "400", description = "Refresh token expirado", 
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, examples = @ExampleObject (value = "Refresh token expirado! Faça o login novamente."))
        )
    })
    @PostMapping("refresh")
    public ResponseEntity<?> refreshToken(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");
        boolean expirado = jwtRefreshService.verificarExpiracao(refreshToken);
        if(expirado){
            return ResponseEntity.status(HttpStatusCode.UNAUTHORIZED).body("Refresh token expirado! Faça o login novamente.");
        }
        String newJwt = jwtService.renovarAccessToken(refreshToken);
        return ResponseEntity.ok(Map.of("accessToken", newJwt));
        
    }

    @PostMapping ("esqueci-a-senha")
    public ResponseEntity<String> esqueciASenha(@RequestBody AuthEsqueciASenhaRequest request){
        
        esqueciASenhaUseCase.executar(request);
        return ResponseEntity.ok("Caso você tenha um usuário cadastrado, será enviado um e-mail contendo o acesso para redefinição da senha");
        
    }

    @PostMapping("redefinir-senha")
    public ResponseEntity<String> redefinirSenha(@RequestBody AuthRedefinirSenhaRequest request){
        redefinirASenhaUseCase.executar(request);
        return ResponseEntity.ok("Senha redefinida com sucesso!");
    }
    
    
}
