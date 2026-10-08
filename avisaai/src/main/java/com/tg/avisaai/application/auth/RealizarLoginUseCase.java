package com.tg.avisaai.application.auth;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.tg.avisaai.infrastructure.persistence.usuario.UsuarioRepositoryImplementation;
import com.tg.avisaai.infrastructure.security.RefreshToken;
import com.tg.avisaai.model.Usuario.Usuario;
import com.tg.avisaai.model.Usuario.UsuarioRepository;
import com.tg.avisaai.model.valueobjects.CPF;
import com.tg.avisaai.model.valueobjects.Email;
import com.tg.avisaai.presentation.dto.auth.AuthLoginRequest;
import com.tg.avisaai.presentation.dto.auth.AuthResponse;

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

    public AuthResponse executar(AuthLoginRequest request){
        Usuario usuario;
        if(request.login().contains("@")){
            usuario = usuarioRepository.buscarPeloEmail(new Email(request.login()));
        } else{
            usuario = usuarioRepository.buscarPeloCpf(new CPF(request.login()));
        }
        if(!usuario.isVerificado()){
            throw new IllegalArgumentException("Usuário ainda não verificou o seu e-mail!");
        }

        if(!usuario.getSenha().matches(request.senha(), passwordEncoder)){
            throw new IllegalArgumentException("Senhas não batem");
        }   
        String accessToken = jwtService.gerarAccessTokenLogin(usuario.getId(), usuario.getRole().name());
        RefreshToken refreshToken = jwtRefreshService.criarRefreshToken(usuario.getId());
        
        return new AuthResponse(accessToken, refreshToken.getToken());


    }
}
