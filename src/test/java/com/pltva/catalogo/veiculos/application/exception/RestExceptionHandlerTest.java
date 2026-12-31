package com.pltva.catalogo.veiculos.application.exception;

import com.pltva.catalogo.veiculos.domain.exception.DomainException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestExceptionHandlerTest {

    private static final String PATH = "/api/v1/veiculos";
    private static final String MSG_CAMPOS_INVALIDOS = "Campos inválidos";
    private static final String MSG_DUPLICADO = "Já existe um veículo com a placa informada";
    private static final String MSG_NAO_ENCONTRADO = "Veículo não encontrado";
    private static final String MSG_CONFLITO = "O veículo foi alterado por outra requisição";
    private static final String MSG_DOMINIO = "Placa inválida. Formatos aceitos: ABC-1234 ou ABC1D23";
    private static final String MSG_DOCUMENTO = "Documento inválido para busca";

    @Mock
    private MessageSource messageSource;

    @Mock
    private HttpServletRequest request;

    @Mock
    private MethodArgumentNotValidException exception;

    @InjectMocks
    private RestExceptionHandler handler;

    @Test
    void shouldReturnBadRequestErroResponseWhenArgumentIsNotValid() {
        when(request.getRequestURI()).thenReturn(PATH);
        when(exception.getFieldErrors()).thenReturn(List.of());

        var response = handler.handlerArgumentNotValid(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
        assertEquals(HttpStatus.BAD_REQUEST.getReasonPhrase(), response.getError());
        assertEquals(MSG_CAMPOS_INVALIDOS, response.getMessage());
        assertEquals(PATH, response.getPath());
        assertNotNull(response.getTimestamp());
    }

    @Test
    void shouldMapEachFieldErrorWithMessageSourceWhenArgumentIsNotValid() {
        var locale = LocaleContextHolder.getLocale();
        var erroPlaca = new FieldError("veiculo", "placa", "default");
        var erroAno = new FieldError("veiculo", "ano", "default");
        when(request.getRequestURI()).thenReturn(PATH);
        when(exception.getFieldErrors()).thenReturn(List.of(erroPlaca, erroAno));
        when(messageSource.getMessage(erroPlaca, locale)).thenReturn("Placa é obrigatória");
        when(messageSource.getMessage(erroAno, locale)).thenReturn("Ano inválido");

        var response = handler.handlerArgumentNotValid(exception, request);

        var fieldErrors = response.getFieldErrors();
        assertEquals(2, fieldErrors.size());
        assertEquals("placa", fieldErrors.get(0).getCampo());
        assertEquals("Placa é obrigatória", fieldErrors.get(0).getMensagem());
        assertEquals("ano", fieldErrors.get(1).getCampo());
        assertEquals("Ano inválido", fieldErrors.get(1).getMensagem());
    }

    @Test
    void shouldReturnEmptyFieldErrorsWhenArgumentHasNoFieldErrors() {
        when(request.getRequestURI()).thenReturn(PATH);
        when(exception.getFieldErrors()).thenReturn(List.of());

        var response = handler.handlerArgumentNotValid(exception, request);

        assertTrue(response.getFieldErrors().isEmpty());
        verifyNoInteractions(messageSource);
    }

    @Test
    void shouldReturnConflictWhenRecursoDuplicado() {
        when(request.getRequestURI()).thenReturn(PATH);

        ResponseEntity<ErroResponse> response =
                handler.handleResourceDuplicate(new RecursoDuplicadoException(MSG_DUPLICADO), request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(MSG_DUPLICADO, response.getBody().getMessage());
        assertEquals(PATH, response.getBody().getPath());
    }

    @Test
    void shouldReturnNotFoundWhenRecursoNaoEncontrado() {
        when(request.getRequestURI()).thenReturn(PATH);

        ResponseEntity<ErroResponse> response =
                handler.handleResourceNotFound(new RecursoNaoEncontradoException(MSG_NAO_ENCONTRADO), request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getBody().getStatus());
        assertEquals(MSG_NAO_ENCONTRADO, response.getBody().getMessage());
        assertEquals(PATH, response.getBody().getPath());
    }

    @Test
    void shouldReturnConflictWhenConflitoException() {
        when(request.getRequestURI()).thenReturn(PATH);

        ResponseEntity<ErroResponse> response =
                handler.handleResourceConflict(new ConflitoException(MSG_CONFLITO), request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(MSG_CONFLITO, response.getBody().getMessage());
    }

    @Test
    void shouldReturnBadRequestWhenDomainException() {
        when(request.getRequestURI()).thenReturn(PATH);

        ResponseEntity<ErroResponse> response =
                handler.handleBadRequest(new DomainException(MSG_DOMINIO), request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getStatus());
        assertEquals(HttpStatus.BAD_REQUEST.getReasonPhrase(), response.getBody().getError());
        assertEquals(MSG_DOMINIO, response.getBody().getMessage());
        assertEquals(PATH, response.getBody().getPath());
    }

    @Test
    void shouldReturnBadRequestWhenDocumentException() {
        when(request.getRequestURI()).thenReturn(PATH);

        ResponseEntity<ErroResponse> response =
                handler.handleBadRequest(new DocumentException(MSG_DOCUMENTO), request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(MSG_DOCUMENTO, response.getBody().getMessage());
    }
}