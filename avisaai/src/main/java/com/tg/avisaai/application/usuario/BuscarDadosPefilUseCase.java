package com.tg.avisaai.application.usuario;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.tg.avisaai.application.exceptions.NotAuthenticatedException;
import com.tg.avisaai.infrastructure.security.SecurityUtils;
import com.tg.avisaai.model.Usuario.Usuario;
import com.tg.avisaai.model.Usuario.UsuarioRepository;
import com.tg.avisaai.presentation.dto.usuario.UsuarioPerfilResponse;

@Service 
public class BuscarDadosPefilUseCase {

    private final UsuarioRepository usuarioRepository;
    private final SecurityUtils securityUtils;

    public BuscarDadosPefilUseCase(UsuarioRepository usuarioRepository, SecurityUtils securityUtils){
        this.usuarioRepository = usuarioRepository;
        this.securityUtils = securityUtils;
    }

    public UsuarioPerfilResponse executar(Authentication authentication) {
        if(authentication != null && authentication.isAuthenticated()){
            return converterParaDto(usuarioRepository.buscarPeloId(SecurityUtils.getUsuarioIdLogado()));
        }
        throw new NotAuthenticatedException("Usuário não autenticado ou AccessToken inválido.");
        
    }

    public UsuarioPerfilResponse converterParaDto(Usuario usuario){
        return new UsuarioPerfilResponse(usuario.getId(), usuario.getNome(), usuario.getEmail().getValue(), usuario.getTelefone().getValue(), usuario.getCpf().getValue());
    }

}
