package com.tg.avisaai.presentation;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.tg.avisaai.application.exceptions.BusinessException;
import com.tg.avisaai.application.exceptions.DomainException;
import com.tg.avisaai.application.exceptions.EmailSendingException;
import com.tg.avisaai.application.exceptions.ExternalResourceException;
import com.tg.avisaai.application.exceptions.NotAuthenticatedException;
import com.tg.avisaai.application.exceptions.NotFoundException;
import com.tg.avisaai.application.exceptions.RequisicaoInvalidaException;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class RestExceptionHandler {
    private ResponseEntity<ApiError> buildResponseEntity(HttpStatus status, String message, HttpServletRequest request) {
        ApiError apiError = new ApiError(
            status.value(),
            status.getReasonPhrase(),
            message,
            request.getRequestURI()
        );  
        return ResponseEntity.status(status).body(apiError);
    }

    @ExceptionHandler (BusinessException.class)
    public ResponseEntity<ApiError> handleBusinessException(BusinessException ex, HttpServletRequest request){
        return buildResponseEntity(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler (DomainException.class)
    public ResponseEntity<ApiError> handleDomainException(DomainException ex, HttpServletRequest request){
        return buildResponseEntity(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler (EmailSendingException.class)
    public ResponseEntity<ApiError> handleEmailSendingException(EmailSendingException ex, HttpServletRequest request){
        return buildResponseEntity(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), request);
    }

    @ExceptionHandler (ExternalResourceException.class)
    public ResponseEntity<ApiError> handleExternalResourceException(ExternalResourceException ex, HttpServletRequest request){
        return buildResponseEntity(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), request);
    }

    @ExceptionHandler (NotAuthenticatedException.class)
    public ResponseEntity<ApiError> handleNotAuthenticatedException(NotAuthenticatedException ex, HttpServletRequest request){
        return buildResponseEntity(HttpStatus.UNAUTHORIZED, ex.getMessage(), request);
    }

    @ExceptionHandler (NotFoundException.class)
    public ResponseEntity<ApiError> handleNotFoundException(NotFoundException ex, HttpServletRequest request){
        return buildResponseEntity(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler (RequisicaoInvalidaException.class)
    public ResponseEntity<ApiError> handleRequisicaoInvalidaException(RequisicaoInvalidaException ex, HttpServletRequest request){
        return buildResponseEntity(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler (JwtException.class)
    public ResponseEntity<ApiError> handleJwtException(JwtException ex, HttpServletRequest request){
        return buildResponseEntity(HttpStatus.UNAUTHORIZED, ex.getMessage(), request);
    }

    @ExceptionHandler (Exception.class)
    public ResponseEntity<ApiError> handleGenericException(Exception ex, HttpServletRequest request){
        return buildResponseEntity(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), request);
    }

    

}
