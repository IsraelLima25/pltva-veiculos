package com.pltva.catalogo.veiculos.application.exception;

import com.pltva.catalogo.veiculos.domain.exception.DomainException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@RestControllerAdvice
@AllArgsConstructor
public class RestExceptionHandler {

    private MessageSource messageSource;

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler({MethodArgumentNotValidException.class})
    public ErroResponse handlerArgumentNotValid(
            MethodArgumentNotValidException exception, HttpServletRequest request) {
        return new ErroResponse(
                Instant.now(),
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                "Campos inválidos",
                request.getRequestURI(),
                extrairErros(exception.getFieldErrors()));
    }

    @ExceptionHandler(RecursoDuplicadoException.class)
    public ResponseEntity<ErroResponse> handleResourceDuplicate(
            RecursoDuplicadoException exception, HttpServletRequest request) {
        var erroResponse =
                new ErroResponse(
                        Instant.now(),
                        HttpStatus.CONFLICT.value(),
                        HttpStatus.CONFLICT.getReasonPhrase(),
                        exception.getMessage(),
                        request.getRequestURI());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(erroResponse);
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> handleResourceNotFound(
            RecursoNaoEncontradoException exception, HttpServletRequest request) {
        var erroResponse =
                new ErroResponse(
                        Instant.now(),
                        HttpStatus.NOT_FOUND.value(),
                        HttpStatus.NOT_FOUND.getReasonPhrase(),
                        exception.getMessage(),
                        request.getRequestURI());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(erroResponse);
        }

    @ExceptionHandler(ConflitoException.class)
    public ResponseEntity<ErroResponse> handleResourceConflict(
            ConflitoException exception, HttpServletRequest request) {
        var erroResponse =
                new ErroResponse(
                        Instant.now(),
                        HttpStatus.CONFLICT.value(),
                        HttpStatus.CONFLICT.getReasonPhrase(),
                        exception.getMessage(),
                        request.getRequestURI());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(erroResponse);
    }

    @ExceptionHandler({DomainException.class, DocumentException.class})
    public ResponseEntity<ErroResponse> handleBadRequest(
            RuntimeException exception, HttpServletRequest request) {
        var erroResponse = new ErroResponse(
                Instant.now(),
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                exception.getMessage(),
                request.getRequestURI());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erroResponse);
    }

    private List<FieldError> extrairErros(
            List<org.springframework.validation.FieldError> fieldErrors) {
        List<FieldError> invalidFields = new ArrayList<>();
        fieldErrors.forEach(
                error -> {
                    FieldError fieldErro =
                            new FieldError(
                                    error.getField(),
                                    messageSource.getMessage(
                                            error, LocaleContextHolder.getLocale()));
                    invalidFields.add(fieldErro);
                });
        return invalidFields;
    }
}