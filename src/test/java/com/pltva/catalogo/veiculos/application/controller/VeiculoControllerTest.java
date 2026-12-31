package com.pltva.catalogo.veiculos.application.controller;

import com.pltva.catalogo.veiculos.application.dto.CadastrarVeiculoRequest;
import com.pltva.catalogo.veiculos.application.dto.CadastrarVeiculoResponse;
import com.pltva.catalogo.veiculos.domain.usecase.ICadastrarVeiculoUseCase;
import java.math.BigDecimal;
import java.net.URI;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VeiculoControllerTest {

    private static final String PLACA = "ABC1D23";
    private static final String MODELO = "Corolla";
    private static final String ANO = "2024";
    private static final String COR = "Prata";
    private static final BigDecimal PRECO = new BigDecimal("125000.00");
    private static final String MARCA = "Toyota";

    @Mock
    private ICadastrarVeiculoUseCase cadastrarVeiculoUseCase;

    @InjectMocks
    private VeiculoController controller;

    @Test
    void shouldReturnCreatedStatusWithBodyWhenVeiculoIsCadastrado() {
        var request = new CadastrarVeiculoRequest(PLACA, MODELO, ANO, COR, PRECO, MARCA);
        var response = responseComPlaca(PLACA);
        when(cadastrarVeiculoUseCase.execute(request)).thenReturn(response);

        ResponseEntity<CadastrarVeiculoResponse> result = controller.cadastrarVeiculo(request);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertSame(response, result.getBody());
        verify(cadastrarVeiculoUseCase).execute(request);
        verifyNoMoreInteractions(cadastrarVeiculoUseCase);
    }

    @Test
    void shouldReturnLocationWithApiPathWhenVeiculoIsCadastrado() {
        var request = new CadastrarVeiculoRequest(PLACA, MODELO, ANO, COR, PRECO, MARCA);
        when(cadastrarVeiculoUseCase.execute(request)).thenReturn(responseComPlaca(PLACA));

        ResponseEntity<CadastrarVeiculoResponse> result = controller.cadastrarVeiculo(request);

        URI location = result.getHeaders().getLocation();
        assertEquals(URI.create("/api/v1/veiculos/" + PLACA), location);
    }

    @Test
    void shouldPropagateExceptionWhenUseCaseThrows() {
        var request = new CadastrarVeiculoRequest(PLACA, MODELO, ANO, COR, PRECO, MARCA);
        var expected = new RuntimeException("erro ao cadastrar");
        when(cadastrarVeiculoUseCase.execute(request)).thenThrow(expected);

        var thrown = assertThrows(
                RuntimeException.class, () -> controller.cadastrarVeiculo(request));

        assertSame(expected, thrown);
        verify(cadastrarVeiculoUseCase).execute(request);
    }

    private CadastrarVeiculoResponse responseComPlaca(String placa) {
        return new CadastrarVeiculoResponse(
                placa, MODELO, ANO, COR, PRECO, MARCA, null, Instant.now(), Instant.now());
    }
}