package com.tg.avisaai.presentation;

import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.server.ResponseStatusException;

import com.tg.avisaai.application.exceptions.BusinessException;
import com.tg.avisaai.application.exceptions.DomainException;
import com.tg.avisaai.application.exceptions.EmailSendingException;
import com.tg.avisaai.application.exceptions.ExternalResourceException;
import com.tg.avisaai.application.exceptions.NotAuthenticatedException;
import com.tg.avisaai.application.exceptions.NotFoundException;
import com.tg.avisaai.application.exceptions.RequisicaoInvalidaException;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class RestExceptionHandler {

    private static final Logger logger =
        LoggerFactory.getLogger(RestExceptionHandler.class);

    private ResponseEntity<ApiError> buildResponseEntity(
            HttpStatusCode status,
            String message,
            HttpServletRequest request) {

        HttpStatus httpStatus = HttpStatus.resolve(status.value());

        ApiError apiError = new ApiError(
            status.value(),
            httpStatus != null
                ? httpStatus.getReasonPhrase()
                : "HTTP Error",
            message,
            request.getRequestURI()
        );

        return ResponseEntity.status(status).body(apiError);
    }

    // =====================================================
    // EXCEÇÕES DE NEGÓCIO
    // =====================================================

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> handleBusinessException(
            BusinessException ex,
            HttpServletRequest request) {

        return buildResponseEntity(
            HttpStatus.BAD_REQUEST,
            ex.getMessage(),
            request
        );
    }

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ApiError> handleDomainException(
            DomainException ex,
            HttpServletRequest request) {

        return buildResponseEntity(
            HttpStatus.BAD_REQUEST,
            ex.getMessage(),
            request
        );
    }

    @ExceptionHandler(RequisicaoInvalidaException.class)
    public ResponseEntity<ApiError> handleRequisicaoInvalidaException(
            RequisicaoInvalidaException ex,
            HttpServletRequest request) {

        return buildResponseEntity(
            HttpStatus.BAD_REQUEST,
            ex.getMessage(),
            request
        );
    }

    // =====================================================
    // RECURSOS NÃO ENCONTRADOS
    // =====================================================

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> handleNotFoundException(
            NotFoundException ex,
            HttpServletRequest request) {

        return buildResponseEntity(
            HttpStatus.NOT_FOUND,
            ex.getMessage(),
            request
        );
    }

    // =====================================================
    // AUTENTICAÇÃO E AUTORIZAÇÃO
    // =====================================================

    @ExceptionHandler(NotAuthenticatedException.class)
    public ResponseEntity<ApiError> handleNotAuthenticatedException(
            NotAuthenticatedException ex,
            HttpServletRequest request) {

        return buildResponseEntity(
            HttpStatus.UNAUTHORIZED,
            ex.getMessage(),
            request
        );
    }

    @ExceptionHandler(JwtException.class)
    public ResponseEntity<ApiError> handleJwtException(
            JwtException ex,
            HttpServletRequest request) {

        return buildResponseEntity(
            HttpStatus.UNAUTHORIZED,
            "Sua sessão está inválida ou expirou.",
            request
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleAccessDeniedException(
            AccessDeniedException ex,
            HttpServletRequest request) {

        return buildResponseEntity(
            HttpStatus.FORBIDDEN,
            "Você não possui permissão para realizar esta operação.",
            request
        );
    }

    // =====================================================
    // VALIDAÇÃO DOS DTOs (@Valid)
    // =====================================================

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationException(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        String mensagem = ex.getBindingResult()
            .getAllErrors()
            .stream()
            .map(erro -> erro.getDefaultMessage() != null
                ? erro.getDefaultMessage()
                : "Valor informado inválido.")
            .distinct()
            .collect(Collectors.joining("\n"));

        if (mensagem.isBlank()) {
            mensagem = "Confira os dados informados.";
        }

        return buildResponseEntity(
            HttpStatus.BAD_REQUEST,
            mensagem,
            request
        );
    }

    // =====================================================
    // VALIDAÇÃO DE RESTRIÇÕES
    // =====================================================

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolationException(
            ConstraintViolationException ex,
            HttpServletRequest request) {

        String mensagem = ex.getConstraintViolations()
            .stream()
            .map(violacao -> violacao.getMessage())
            .distinct()
            .sorted()
            .collect(Collectors.joining("\n"));

        if (mensagem.isBlank()) {
            mensagem = "Confira os dados informados.";
        }

        return buildResponseEntity(
            HttpStatus.BAD_REQUEST,
            mensagem,
            request
        );
    }

    // =====================================================
    // JSON INVÁLIDO
    // =====================================================

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleInvalidJsonException(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {

        return buildResponseEntity(
            HttpStatus.BAD_REQUEST,
            "Os dados enviados estão incorretos ou incompletos.",
            request
        );
    }

    // =====================================================
    // PARÂMETROS INVÁLIDOS
    // =====================================================

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatchException(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request) {

        return buildResponseEntity(
            HttpStatus.BAD_REQUEST,
            "O parâmetro '" + ex.getName()
                + "' possui um valor inválido.",
            request
        );
    }

    // =====================================================
    // REQUISIÇÕES MULTIPART
    // =====================================================

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ApiError> handleMissingPartException(
            MissingServletRequestPartException ex,
            HttpServletRequest request) {

        return buildResponseEntity(
            HttpStatus.BAD_REQUEST,
            "A requisição está incompleta. Confira os dados enviados.",
            request
        );
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiError> handleMaxUploadSizeException(
            MaxUploadSizeExceededException ex,
            HttpServletRequest request) {

        return buildResponseEntity(
            HttpStatus.PAYLOAD_TOO_LARGE,
            "O arquivo enviado excede o tamanho máximo permitido.",
            request
        );
    }

    // =====================================================
    // ENVIO DE E-MAIL
    // =====================================================

    @ExceptionHandler(EmailSendingException.class)
    public ResponseEntity<ApiError> handleEmailSendingException(
            EmailSendingException ex,
            HttpServletRequest request) {

        logger.error("Falha no envio de e-mail.", ex);

        return buildResponseEntity(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Não foi possível enviar o e-mail. Tente novamente mais tarde.",
            request
        );
    }

    // =====================================================
    // RECURSOS EXTERNOS
    // =====================================================

    @ExceptionHandler(ExternalResourceException.class)
    public ResponseEntity<ApiError> handleExternalResourceException(
            ExternalResourceException ex,
            HttpServletRequest request) {

        logger.error("Falha ao acessar um recurso externo.", ex);

        return buildResponseEntity(
            HttpStatus.BAD_GATEWAY,
            "Não foi possível acessar um serviço externo. Tente novamente mais tarde.",
            request
        );
    }

    // =====================================================
    // RESPONSE STATUS EXCEPTION
    // =====================================================

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> handleResponseStatusException(
            ResponseStatusException ex,
            HttpServletRequest request) {

        String mensagem = ex.getReason() != null
            ? ex.getReason()
            : "Não foi possível realizar esta operação.";

        return buildResponseEntity(
            ex.getStatusCode(),
            mensagem,
            request
        );
    }

    // =====================================================
    // EXCEÇÕES INESPERADAS
    // =====================================================

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGenericException(
            Exception ex,
            HttpServletRequest request) {

        logger.error(
            "Erro inesperado na requisição {} {}",
            request.getMethod(),
            request.getRequestURI(),
            ex
        );

        return buildResponseEntity(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Ocorreu um erro inesperado. Tente novamente mais tarde.",
            request
        );
    }
}