package com.pltva.catalogo.veiculos.infra;

import com.pltva.catalogo.veiculos.application.mapper.VeiculoMapper;
import com.pltva.catalogo.veiculos.domain.entity.Veiculo;
import com.pltva.catalogo.veiculos.infra.database.documents.IVeiculoRepository;
import com.pltva.catalogo.veiculos.infra.database.documents.VeiculoDocument;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VeiculoDatabaseAdapterTest {

    private static final String PLACA = "ABC1D23";
    private static final String MSG_CHAVE_DUPLICADA = "chave duplicada";

    @Mock
    private VeiculoMapper mapper;

    @Mock
    private IVeiculoRepository repository;

    @InjectMocks
    private VeiculoDatabaseAdapter adapter;

    @Test
    void shouldReturnMappedVeiculoWhenSaveIsCalled() {
        var veiculo = mock(Veiculo.class);
        var documentParaSalvar = mock(VeiculoDocument.class);
        var documentSalvo = mock(VeiculoDocument.class);
        var veiculoDominio = mock(Veiculo.class);
        when(mapper.toVeiculoDocument(veiculo)).thenReturn(documentParaSalvar);
        when(repository.save(documentParaSalvar)).thenReturn(documentSalvo);
        when(mapper.toVeiculoDomain(documentSalvo)).thenReturn(veiculoDominio);

        var result = adapter.save(veiculo);

        assertSame(veiculoDominio, result);
        verify(mapper).toVeiculoDocument(veiculo);
        verify(repository).save(documentParaSalvar);
        verify(mapper).toVeiculoDomain(documentSalvo);
        verifyNoMoreInteractions(repository, mapper);
    }

    @Test
    void shouldReturnTrueWhenPlacaExists() {
        when(repository.existsByPlaca(PLACA)).thenReturn(true);

        assertTrue(adapter.existsByPlaca(PLACA));

        verify(repository).existsByPlaca(PLACA);
        verifyNoInteractions(mapper);
    }

    @Test
    void shouldReturnFalseWhenPlacaDoesNotExist() {
        when(repository.existsByPlaca(PLACA)).thenReturn(false);

        assertFalse(adapter.existsByPlaca(PLACA));

        verify(repository).existsByPlaca(PLACA);
        verifyNoInteractions(mapper);
    }
}