package com.tg.avisaai.application.usuario;

import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.tg.avisaai.application.exceptions.BusinessException;
import com.tg.avisaai.application.exceptions.DomainException;
import com.tg.avisaai.application.exceptions.NotAuthenticatedException;
import com.tg.avisaai.application.shared.ValidarCodigoService;
import com.tg.avisaai.model.Usuario.Usuario;
import com.tg.avisaai.model.Usuario.UsuarioRepository;
import com.tg.avisaai.model.valueobjects.Email;
import com.tg.avisaai.model.valueobjects.Telefone;
import com.tg.avisaai.presentation.dto.usuario.UsuarioAtualizarRequest;

@Service
public class AtualizarUsuarioUseCase {

    private final UsuarioRepository usuarioRepository;
    private final ValidarCodigoService validarCodigoService;
    private final PasswordEncoder passwordEncoder;

    public AtualizarUsuarioUseCase(
        PasswordEncoder passwordEncoder,
        UsuarioRepository usuarioRepository,
        ValidarCodigoService validarCodigoService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.validarCodigoService = validarCodigoService;
        this.passwordEncoder = passwordEncoder;
    }

    public void executar(String id, UsuarioAtualizarRequest request) {

        Usuario usuario = usuarioRepository.buscarPeloId(id);

        if (usuario == null) {
            throw new DomainException("Usuário não encontrado.");
        }

        
        if (request.senhaAtual() == null ||
            request.senhaAtual().isBlank() ||
            !usuario.getSenha().matches(
                request.senhaAtual(),
                passwordEncoder
            )) {

            throw new NotAuthenticatedException(
                "Senha atual está incorreta."
            );
        }

        Email novoEmail = null;
        String emailParaVerificar = null;
        boolean emailAlterado = false;

        if (request.email() != null &&
            !request.email().isBlank()) {

            emailParaVerificar = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

            novoEmail = new Email(emailParaVerificar);

            emailAlterado = !novoEmail.equals(usuario.getEmail());
                
            if (emailAlterado) {

                if (usuarioRepository.existePeloEmail(novoEmail)) {

                    throw new BusinessException(
                        "Já existe usuário com esse e-mail."
                    );
                }

                Usuario usuarioComEmailProvisorio =
                    usuarioRepository.buscarPeloEmailProvisorio(
                        novoEmail
                    );

                if (usuarioComEmailProvisorio != null &&
                    !usuarioComEmailProvisorio.getId()
                        .equals(usuario.getId())) {

                    throw new BusinessException(
                        "Já existe uma solicitação de alteração para esse e-mail."
                    );
                }
            }
        }

        boolean alterarSenha =
            request.novaSenha() != null &&
            !request.novaSenha().isBlank();

        boolean informouConfirmacao =
            request.confirmarNovaSenha() != null &&
            !request.confirmarNovaSenha().isBlank();

        if (alterarSenha || informouConfirmacao) {

            if (!alterarSenha ||
                !informouConfirmacao ||
                !request.novaSenha().equals(
                    request.confirmarNovaSenha()
                )) {

                throw new BusinessException(
                    "As senhas não coincidem."
                );
            }
        }

        Telefone novoTelefone = null;

        if (request.telefone() != null &&
            !request.telefone().isBlank()) {

            novoTelefone = new Telefone(request.telefone());
        }

      
        if (request.nome() != null &&
            !request.nome().isBlank()) {

            usuario.setNome(request.nome().trim());
        }

      
        if (novoTelefone != null) {

            usuario.setTelefone(novoTelefone);
        }

     

        if (alterarSenha) {

            usuario.alterarSenha(
                request.novaSenha(),
                passwordEncoder
            );
        }

        if (emailAlterado) {

            usuario.setEmailProvisorio(novoEmail);

         
        }

       
        usuarioRepository.atualizar(usuario);

        if (emailAlterado) {

            validarCodigoService.gerarCodigoVerificacao(
                emailParaVerificar
            );
        }
    }
}