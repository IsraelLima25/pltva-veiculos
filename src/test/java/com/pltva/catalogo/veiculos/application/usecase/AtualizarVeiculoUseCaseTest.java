package com.pltva.catalogo.veiculos.application.usecase;

import com.pltva.catalogo.veiculos.application.dto.AtualizarVeiculoRequest;
import com.pltva.catalogo.veiculos.application.dto.AtualizarVeiculoResponse;
import com.pltva.catalogo.veiculos.application.exception.ConflitoException;
import com.pltva.catalogo.veiculos.application.exception.RecursoDuplicadoException;
import com.pltva.catalogo.veiculos.application.exception.RecursoNaoEncontradoException;
import com.pltva.catalogo.veiculos.application.mapper.VeiculoMapper;
import com.pltva.catalogo.veiculos.domain.entity.Veiculo;
import com.pltva.catalogo.veiculos.domain.enums.StatusVeiculo;
import com.pltva.catalogo.veiculos.domain.exception.DomainException;
import com.pltva.catalogo.veiculos.domain.repository.IVeiculoDatabaseAdapter;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.OptimisticLockingFailureException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AtualizarVeiculoUseCaseTest {

    private static final String PLACA = "ABC1D23";
    private static final String MODELO_NOVO = "Civic";
    private static final String ANO_NOVO = "2025";
    private static final String COR_NOVA = "Preto";
    private static final BigDecimal PRECO_NOVO = new BigDecimal("118000.00");
    private static final String MARCA_NOVA = "Honda";
    private static final StatusVeiculo STATUS_NOVO = StatusVeiculo.VENDIDO;
    private static final Instant CRIACAO = Instant.parse("2026-01-01T10:00:00Z");
    private static final String MSG_NAO_ENCONTRADO = "Veículo não encontrado";
    private static final String MSG_CONFLITO = "O veículo foi alterado por outra requisição. Consulte e tente novamente";
    private static final String MSG_DUPLICADO = "Já existe um veículo com a placa informada";
    private static final String MSG_ANO = "Ano inválido. Deve ter 4 dígitos.";

    @Mock
    private IVeiculoDatabaseAdapter veiculoDatabaseAdapter;

    @Mock
    private VeiculoMapper mapper;

    @Mock
    private Veiculo veiculo;

    @InjectMocks
    private AtualizarVeiculoUseCase useCase;

    @Test
    void shouldUpdateVeiculoWithRequestDataAndReturnMappedResponseWhenVeiculoExists() {
        var response = new AtualizarVeiculoResponse(
                PLACA, MODELO_NOVO, ANO_NOVO, COR_NOVA, PRECO_NOVO, MARCA_NOVA,
                STATUS_NOVO, CRIACAO, Instant.now());
        when(veiculoDatabaseAdapter.findByPlaca(PLACA)).thenReturn(Optional.of(veiculo));
        when(veiculo.getDataCriacao()).thenReturn(CRIACAO);
        when(veiculoDatabaseAdapter.save(veiculo)).thenReturn(veiculo);
        when(mapper.toAtualizarVeiculoResponse(veiculo)).thenReturn(response);

        var result = useCase.execute(PLACA, requestValido());

        assertSame(response, result);
        verify(veiculo).atualizar(
                eq(PLACA),
                eq(MODELO_NOVO),
                eq(ANO_NOVO),
                eq(STATUS_NOVO),
                eq(COR_NOVA),
                eq(PRECO_NOVO),
                eq(MARCA_NOVA),
                eq(CRIACAO),
                any(Instant.class));
        verify(veiculoDatabaseAdapter).save(veiculo);
        verify(mapper).toAtualizarVeiculoResponse(veiculo);
    }

    @Test
    void shouldThrowRecursoNaoEncontradoExceptionAndNotUpdateWhenVeiculoDoesNotExist() {
        when(veiculoDatabaseAdapter.findByPlaca(PLACA)).thenReturn(Optional.empty());

        var thrown = assertThrows(RecursoNaoEncontradoException.class, () -> useCase.execute(PLACA, requestValido()));

        assertEquals(MSG_NAO_ENCONTRADO, thrown.getMessage());
        verifyNoInteractions(veiculo);
        verify(veiculoDatabaseAdapter, never()).save(any(Veiculo.class));
        verifyNoInteractions(mapper);
    }

    @Test
    void shouldPropagateDomainExceptionAndNotSaveWhenEntityRejectsValues() {
        when(veiculoDatabaseAdapter.findByPlaca(PLACA)).thenReturn(Optional.of(veiculo));
        doThrow(new DomainException(MSG_ANO))
                .when(veiculo).atualizar(any(), any(), any(), any(), any(), any(), any(), any(), any());

        var thrown = assertThrows(DomainException.class, () -> useCase.execute(PLACA, requestValido()));

        assertEquals(MSG_ANO, thrown.getMessage());
        verify(veiculoDatabaseAdapter, never()).save(any(Veiculo.class));
        verifyNoInteractions(mapper);
    }

    @Test
    void shouldThrowConflitoExceptionAndNotMapWhenSaveFailsWithOptimisticLock() {
        when(veiculoDatabaseAdapter.findByPlaca(PLACA)).thenReturn(Optional.of(veiculo));
        when(veiculo.getDataCriacao()).thenReturn(CRIACAO);
        when(veiculoDatabaseAdapter.save(veiculo))
                .thenThrow(new OptimisticLockingFailureException("versão desatualizada"));

        var thrown = assertThrows(ConflitoException.class, () -> useCase.execute(PLACA, requestValido()));

        assertEquals(MSG_CONFLITO, thrown.getMessage());
        verifyNoInteractions(mapper);
    }

    @Test
    void shouldThrowRecursoDuplicadoExceptionAndNotMapWhenSaveFailsWithDuplicateKey() {
        when(veiculoDatabaseAdapter.findByPlaca(PLACA)).thenReturn(Optional.of(veiculo));
        when(veiculo.getDataCriacao()).thenReturn(CRIACAO);
        when(veiculoDatabaseAdapter.save(veiculo))
                .thenThrow(new DuplicateKeyException("chave duplicada"));

        var thrown = assertThrows(RecursoDuplicadoException.class, () -> useCase.execute(PLACA, requestValido()));

        assertEquals(MSG_DUPLICADO, thrown.getMessage());
        verifyNoInteractions(mapper);
    }

    private AtualizarVeiculoRequest requestValido() {
        return new AtualizarVeiculoRequest(
                MODELO_NOVO, ANO_NOVO, COR_NOVA, PRECO_NOVO, MARCA_NOVA, STATUS_NOVO);
    }
}