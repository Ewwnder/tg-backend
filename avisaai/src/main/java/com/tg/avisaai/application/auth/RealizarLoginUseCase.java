package com.tg.avisaai.application.auth;


import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.tg.avisaai.application.exceptions.BusinessException;
import com.tg.avisaai.application.exceptions.DomainException;
import com.tg.avisaai.application.exceptions.NotAuthenticatedException;
import com.tg.avisaai.infrastructure.security.security_entities.RefreshToken;
import com.tg.avisaai.model.Usuario.Usuario;
import com.tg.avisaai.model.Usuario.UsuarioRepository;
import com.tg.avisaai.model.valueobjects.CPF;
import com.tg.avisaai.model.valueobjects.Email;
import com.tg.avisaai.presentation.dto.auth.AuthLoginRequest;
import com.tg.avisaai.presentation.dto.auth.AuthLoginResponse;

@Service
public class RealizarLoginUseCase {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtRefreshService jwtRefreshService;

    public RealizarLoginUseCase(JwtService jwtService, 
        PasswordEncoder passwordEncoder, 
        UsuarioRepository usuarioRepository,
        JwtRefreshService jwtRefreshService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtRefreshService = jwtRefreshService;
    }

    public AuthLoginResponse executar(AuthLoginRequest request){
        Usuario usuario;
        if(request.login().contains("@")){
            usuario = usuarioRepository.buscarPeloEmail(new Email(request.login()));
        } else{
            usuario = usuarioRepository.buscarPeloCpf(new CPF(request.login()));
        }
        if(!usuario.isVerificado()){
            throw new BusinessException("Usuário ainda não verificou o seu e-mail!");
        }

        if(!usuario.getSenha().matches(request.senha(), passwordEncoder)){
            throw new NotAuthenticatedException("Senha ou login informado não estão corretos");
        }   
        String accessToken = jwtService.gerarAccessTokenLogin(usuario.getId(), usuario.getRole().name());
        RefreshToken refreshToken = jwtRefreshService.criarRefreshToken(usuario.getId());
        
        return new AuthLoginResponse(accessToken, refreshToken.getToken());


    }
}
