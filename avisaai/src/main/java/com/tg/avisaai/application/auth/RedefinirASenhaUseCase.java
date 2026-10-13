package com.tg.avisaai.application.auth;

import com.tg.avisaai.infrastructure.persistence.security_persistence.RedefinirSenhaTokenRepository;
import com.tg.avisaai.infrastructure.security.security_entities.RedefinirSenhaToken;
import com.tg.avisaai.infrastructure.validations.password.Password;
import com.tg.avisaai.model.Usuario.Usuario;
import com.tg.avisaai.model.Usuario.UsuarioRepository;
import com.tg.avisaai.presentation.dto.auth.AuthRedefinirSenhaRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RedefinirASenhaUseCase {

    private final RedefinirSenhaTokenRepository redefinirSenhaTokenRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public RedefinirASenhaUseCase(RedefinirSenhaTokenRepository redefinirSenhaTokenRepository,
                                  UsuarioRepository usuarioRepository,
                                  PasswordEncoder passwordEncoder){
        this.redefinirSenhaTokenRepository = redefinirSenhaTokenRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void executar(AuthRedefinirSenhaRequest request){
        String senha = request.novaSenha();
        String senhaConfirm = request.novaSenhaConfirm();
        if(!senha.equals(senhaConfirm)){
            throw new IllegalArgumentException("Senha e confirmação não batem");
        }
        RedefinirSenhaToken redefinirSenhaToken = redefinirSenhaTokenRepository.findByToken(request.token()).orElseThrow(()-> new RuntimeException("Token inválido"));
        Usuario usuario = usuarioRepository.buscarPeloId(redefinirSenhaToken.getUsuarioId());

        usuario.alterarSenha(senha, passwordEncoder);
        usuarioRepository.atualizar(usuario);
        redefinirSenhaTokenRepository.delete(redefinirSenhaToken);

    }
}
