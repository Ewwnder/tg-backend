package com.tg.avisaai.application.shared;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.tg.avisaai.application.exceptions.NotFoundException;
import com.tg.avisaai.application.exceptions.BusinessException;
import com.tg.avisaai.infrastructure.mail.MailSenderImplementation;
import com.tg.avisaai.infrastructure.persistence.usuario.CodigoRepositoryMongo;
import com.tg.avisaai.model.Usuario.CodigoVerificacao;
import com.tg.avisaai.model.Usuario.Usuario;
import com.tg.avisaai.model.Usuario.UsuarioRepository;
import com.tg.avisaai.model.valueobjects.Email;

@Service
public class ValidarCodigoService {

    private static final String CARACTERES =
        "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private static final int TAMANHO_CODIGO = 8;

    private static final int EXPIRACAO_MINUTOS = 15;

    private final SecureRandom random = new SecureRandom();

    private final CodigoRepositoryMongo codigoRepositoryMongo;
    private final UsuarioRepository usuarioRepository;
    private final MailSenderImplementation mailSenderImplementation;

    public ValidarCodigoService(
        CodigoRepositoryMongo codigoRepositoryMongo,
        UsuarioRepository usuarioRepository,
        MailSenderImplementation mailSenderImplementation
    ) {
        this.codigoRepositoryMongo = codigoRepositoryMongo;
        this.usuarioRepository = usuarioRepository;
        this.mailSenderImplementation = mailSenderImplementation;
    }

    // =====================================================
    // VALIDAR CÓDIGO
    // =====================================================

    public Boolean validarCodigo(String email, String codigo) {

        if (email == null || email.isBlank() ||
            codigo == null || codigo.isBlank()) {

            return false;
        }

        String emailNormalizado = normalizarEmail(email);

        CodigoVerificacao code = codigoRepositoryMongo
            .findFirstByEmailOrderByDataCriacaoDesc(emailNormalizado)
            .orElse(null);

        if (code == null) {
            return false;
        }

        // VALIDAR CÓDIGO

        if (!code.getCodigo().equals(codigo.trim())) {
            return false;
        }

        // VALIDAR EXPIRAÇÃO

        if (code.getDataCriacao() == null ||
            !code.getDataCriacao()
                .plusSeconds(EXPIRACAO_MINUTOS * 60L)
                .isAfter(Instant.now())) {

            return false;
        }

        Email emailVO = new Email(emailNormalizado);

        // BUSCAR PELO E-MAIL PROVISÓRIO

        Usuario usuarioProvisorio = usuarioRepository
            .buscarPeloEmailProvisorio(emailVO);

        boolean confirmado;

        if (usuarioProvisorio != null) {

            // CONFIRMAÇÃO DE ALTERAÇÃO DE E-MAIL

            confirmado = confirmarAlteracaoEmail(
                usuarioProvisorio,
                emailVO
            );

        } else {

            // VERIFICAR SE O E-MAIL DEFINITIVO EXISTE
            // ANTES DE REALIZAR A BUSCA

            if (!usuarioRepository.existePeloEmail(emailVO)) {
                return false;
            }

            Usuario usuarioDefinitivo = usuarioRepository
                .buscarPeloEmail(emailVO);

            // CONFIRMAÇÃO INICIAL DE CADASTRO

            confirmado = confirmarCadastro(usuarioDefinitivo);
        }

        // INVALIDAR OS CÓDIGOS APÓS A CONFIRMAÇÃO

        if (confirmado) {

            codigoRepositoryMongo.deleteAllByEmail(
                emailNormalizado
            );
        }

        return confirmado;
    }
    // =====================================================
    // CONFIRMAR CADASTRO
    // =====================================================

  private boolean confirmarCadastro(Usuario usuario) {

        if (usuario.ehVerificado()) {
            return false;
        }

        usuario.verificar();

        usuarioRepository.atualizar(usuario);

        return true;
    }
    // =====================================================
    // CONFIRMAR ALTERAÇÃO DE E-MAIL
    // =====================================================
    private boolean confirmarAlteracaoEmail(
        Usuario usuario,
        Email novoEmail
    ) {

        if (usuario.getEmailProvisorio() == null) {
            return false;
        }

        if (!novoEmail.equals(usuario.getEmailProvisorio())) {
            return false;
        }

        // VERIFICAR SE O NOVO E-MAIL CONTINUA DISPONÍVEL

        if (usuarioRepository.existePeloEmail(novoEmail)) {

            Usuario usuarioComEmail = usuarioRepository
                .buscarPeloEmail(novoEmail);

            if (!usuarioComEmail.getId().equals(usuario.getId())) {

                throw new BusinessException(
                    "Já existe usuário com esse e-mail."
                );
            }
        }

        // TRANSFORMAR E-MAIL PROVISÓRIO EM DEFINITIVO

        usuario.setEmail(usuario.getEmailProvisorio());

        // LIMPAR E-MAIL PROVISÓRIO

        usuario.setEmailProvisorio(null);

        // PERSISTIR ALTERAÇÃO

        usuarioRepository.atualizar(usuario);

        return true;
    }

    // =====================================================
    // GERAR CÓDIGO DE VERIFICAÇÃO
    // =====================================================
public void gerarCodigoVerificacao(String email) {

    String emailNormalizado = normalizarEmail(email);

    Email emailVO = new Email(emailNormalizado);

    // BUSCAR PELO E-MAIL PROVISÓRIO
    Usuario usuarioProvisorio = usuarioRepository
        .buscarPeloEmailProvisorio(emailVO);

    Usuario usuarioDefinitivo = null;

    // SOMENTE BUSCAR PELO E-MAIL DEFINITIVO SE EXISTIR
    if (usuarioRepository.existePeloEmail(emailVO)) {

        usuarioDefinitivo = usuarioRepository
            .buscarPeloEmail(emailVO);
    }

    // VERIFICAR CONFLITO ENTRE USUÁRIOS
    if (usuarioProvisorio != null &&
        usuarioDefinitivo != null &&
        !usuarioProvisorio.getId()
            .equals(usuarioDefinitivo.getId())) {

        throw new BusinessException(
            "Já existe usuário com esse e-mail."
        );
    }

    // IDENTIFICAR O USUÁRIO
    Usuario usuario = usuarioProvisorio != null
        ? usuarioProvisorio
        : usuarioDefinitivo;

    if (usuario == null) {
        throw new NotFoundException(
            "Usuário não encontrado."
        );
    }

    // GERAR CÓDIGO
    String codigo = gerarCodigo();

    // INVALIDAR CÓDIGOS ANTERIORES
    codigoRepositoryMongo.deleteAllByEmail(
        emailNormalizado
    );

    // SALVAR NOVO CÓDIGO
    CodigoVerificacao codigoVerificacao =
        new CodigoVerificacao(
            emailNormalizado,
            codigo
        );

    codigoRepositoryMongo.save(codigoVerificacao);

    // ENVIAR E-MAIL
    mailSenderImplementation.enviarCodigoVerificacao(
        emailNormalizado,
        usuario.getNome(),
        codigo
    );
}

    // =====================================================
    // GERAR CÓDIGO ALEATÓRIO
    // =====================================================

    private String gerarCodigo() {

        StringBuilder sb = new StringBuilder(TAMANHO_CODIGO);

        for (int i = 0; i < TAMANHO_CODIGO; i++) {

            sb.append(
                CARACTERES.charAt(
                    random.nextInt(CARACTERES.length())
                )
            );
        }

        return sb.toString();
    }

    // =====================================================
    // NORMALIZAR E-MAIL
    // =====================================================

    private String normalizarEmail(String email) {

        return email.trim().toLowerCase(Locale.ROOT);
    }
}