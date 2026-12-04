package com.tg.avisaai.application.usuario;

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

        // VALIDAR SENHA ATUAL
        if (!usuario.getSenha().matches(
            request.senhaAtual(), passwordEncoder
        )) {
            throw new NotAuthenticatedException(
                "Senha atual está incorreta."
            );
        }

        boolean emailAlterado = false;
        Email novoEmail = null;

        // VALIDAR ALTERAÇÃO DE E-MAIL
        if (request.email() != null && !request.email().isBlank()) {

            novoEmail = new Email(
                request.email().trim().toLowerCase()
            );

            emailAlterado = !novoEmail.equals(usuario.getEmail());

            if (emailAlterado) {

                if (usuarioRepository.existePeloEmail(novoEmail)) {
                    throw new BusinessException(
                        "Já existe usuário com esse e-mail."
                    );
                }

                Usuario usuarioComEmailProvisorio =
                    usuarioRepository.buscarPeloEmailProvisorio(novoEmail);

                if (usuarioComEmailProvisorio != null &&
                    !usuarioComEmailProvisorio.getId().equals(usuario.getId())) {

                    throw new BusinessException(
                        "Já existe uma solicitação de alteração para esse e-mail."
                    );
                }
            }
        }

        // VALIDAR E ALTERAR SENHA
        if (request.novaSenha() != null &&
            !request.novaSenha().isBlank()) {

            if (!request.novaSenha().equals(request.confirmarNovaSenha())) {
                throw new BusinessException(
                    "As senhas não coincidem."
                );
            }

            usuario.alterarSenha(
                request.novaSenha(),
                passwordEncoder
            );
        }

        // ALTERAR NOME
        if (request.nome() != null && !request.nome().isBlank()) {
            usuario.setNome(request.nome());
        }

        // ALTERAR TELEFONE
        if (request.telefone() != null &&
            !request.telefone().isBlank()) {

            usuario.setTelefone(
                new Telefone(request.telefone())
            );
        }

        // ALTERAR E-MAIL PROVISÓRIO
        if (emailAlterado) {
            usuario.setEmailProvisorio(novoEmail);
            
        }

        // PRIMEIRO: SALVAR NO BANCO
        usuarioRepository.atualizar(usuario);

        // DEPOIS: GERAR E ENVIAR O CÓDIGO
        if (emailAlterado) {
            validarCodigoService.gerarCodigoVerificacao(
                request.email().trim().toLowerCase()
            );
        }
    }
}