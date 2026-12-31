package com.pltva.catalogo.veiculos.domain.entity;

import com.pltva.catalogo.veiculos.domain.enums.StatusVeiculo;
import com.pltva.catalogo.veiculos.domain.exception.DomainException;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VeiculoTest {

    private static final String ID = "65a1f0c2e4b0a1b2c3d4e5f6";
    private static final String PLACA = "ABC1D23";
    private static final String PLACA_ANTIGA = "ABC-1234";
    private static final String PLACA_NOVA = "XYZ9W87";
    private static final String MODELO = "Corolla";
    private static final String MODELO_NOVO = "Civic";
    private static final String ANO = "2024";
    private static final String ANO_NOVO = "2025";
    private static final String COR = "Prata";
    private static final BigDecimal PRECO = new BigDecimal("125000.00");
    private static final String MARCA = "Toyota";
    private static final String MSG_PLACA = "Placa inválida. Formatos aceitos: ABC-1234 ou ABC1D23";
    private static final String MSG_ANO = "Ano inválido. Deve ter 4 dígitos.";
    private static final String MSG_MODELO = "Modelo não pode ser vazio";
    private static final String COR_NOVA = "Verde";
    private static final BigDecimal PRECO_NOVO = new BigDecimal("120000000");
    private static final String MARCA_NOVA = "Jaguar";

    @Test
    void shouldCreateVeiculoWithAVendaStatusAndNullIdWhenNovoVeiculoIsCalled() {
        var veiculo = novoVeiculoValido();

        assertNull(veiculo.getId());
        assertEquals(PLACA, veiculo.getPlaca());
        assertEquals(MODELO, veiculo.getModelo());
        assertEquals(ANO, veiculo.getAno());
        assertEquals(COR, veiculo.getCor());
        assertEquals(PRECO, veiculo.getPreco());
        assertEquals(MARCA, veiculo.getMarca());
        assertEquals(StatusVeiculo.A_VENDA, veiculo.getStatusVeiculo());
        assertNotNull(veiculo.getDataCriacao());
        assertNotNull(veiculo.getDataAtualizacao());
    }

    @ParameterizedTest
    @ValueSource(strings = {PLACA, PLACA_ANTIGA})
    void shouldAcceptPlacaWhenFormatIsValidInNovoVeiculo(String placa) {
        var veiculo = Veiculo.novoVeiculo(placa, MODELO, ANO, COR, PRECO, MARCA);

        assertEquals(placa, veiculo.getPlaca());
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc1d23", "ABC12345", "AB-1234", "ABC-123", "ABCD123", "ABC 1234"})
    void shouldThrowDomainExceptionWhenNovoVeiculoHasInvalidPlaca(String placa) {
        var thrown = assertThrows(
                DomainException.class, () -> Veiculo.novoVeiculo(placa, MODELO, ANO, COR, PRECO, MARCA));

        assertEquals(MSG_PLACA, thrown.getMessage());
    }

    @Test
    void shouldThrowDomainExceptionWhenNovoVeiculoHasNullPlaca() {
        var thrown = assertThrows(
                DomainException.class, () -> Veiculo.novoVeiculo(null, MODELO, ANO, COR, PRECO, MARCA));

        assertEquals(MSG_PLACA, thrown.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"24", "20245", "abcd", "202a"})
    void shouldThrowDomainExceptionWhenNovoVeiculoHasInvalidAno(String ano) {
        var thrown = assertThrows(
                DomainException.class, () -> Veiculo.novoVeiculo(PLACA, MODELO, ano, COR, PRECO, MARCA));

        assertEquals(MSG_ANO, thrown.getMessage());
    }

    @Test
    void shouldThrowDomainExceptionWhenNovoVeiculoHasNullAno() {
        var thrown = assertThrows(
                DomainException.class, () -> Veiculo.novoVeiculo(PLACA, MODELO, null, COR, PRECO, MARCA));

        assertEquals(MSG_ANO, thrown.getMessage());
    }

    @Test
    void shouldKeepAllFieldsWhenVeiculoExistenteIsCalled() {
        var criacao = Instant.parse("2026-01-01T10:00:00Z");
        var atualizacao = Instant.parse("2026-01-02T10:00:00Z");

        var veiculo = Veiculo.veiculoExistente(
                ID, PLACA, MODELO, ANO, StatusVeiculo.VENDIDO, COR, PRECO, MARCA, criacao, atualizacao, 10L);

        assertEquals(ID, veiculo.getId());
        assertEquals(PLACA, veiculo.getPlaca());
        assertEquals(MODELO, veiculo.getModelo());
        assertEquals(ANO, veiculo.getAno());
        assertEquals(StatusVeiculo.VENDIDO, veiculo.getStatusVeiculo());
        assertEquals(COR, veiculo.getCor());
        assertEquals(PRECO, veiculo.getPreco());
        assertEquals(MARCA, veiculo.getMarca());
        assertEquals(criacao, veiculo.getDataCriacao());
        assertEquals(atualizacao, veiculo.getDataAtualizacao());
    }

    @Test
    void shouldThrowDomainExceptionWhenVeiculoExistenteHasInvalidPlaca() {
        var agora = Instant.now();

        var thrown = assertThrows(
                DomainException.class,
                () -> Veiculo.veiculoExistente(
                        ID, "invalida", MODELO, ANO, StatusVeiculo.A_VENDA, COR, PRECO, MARCA, agora, agora, 10L));

        assertEquals(MSG_PLACA, thrown.getMessage());
    }

    @Test
    void shouldUpdatePlacaModeloAndAnoWhenAtualizarIsCalled() {
        var veiculo = novoVeiculoValido();
        var antigo = Instant.parse("2026-01-02T10:00:00Z");
        var futuro = Instant.now().plus(1L, ChronoUnit.HOURS);
        veiculo.atualizar(PLACA_NOVA, MODELO_NOVO, ANO_NOVO, StatusVeiculo.A_VENDA,
                COR_NOVA, PRECO_NOVO, MARCA_NOVA, antigo, futuro);

        assertEquals(PLACA_NOVA, veiculo.getPlaca());
        assertEquals(MODELO_NOVO, veiculo.getModelo());
        assertEquals(ANO_NOVO, veiculo.getAno());
    }

    @Test
    void shouldUpdateDataAtualizacaoWhenAtualizarIsCalled() {
        var antigo = Instant.parse("2026-01-02T10:00:00Z");
        var futuro = Instant.now().plus(1L, ChronoUnit.HOURS);
        var veiculo = Veiculo.veiculoExistente(
                ID, PLACA, MODELO, ANO, StatusVeiculo.A_VENDA, COR, PRECO, MARCA, antigo, antigo, 10L);

        veiculo.atualizar(PLACA_NOVA, MODELO_NOVO, ANO_NOVO, StatusVeiculo.A_VENDA,
                COR, PRECO, MARCA, antigo, futuro);

        assertTrue(veiculo.getDataAtualizacao().isAfter(antigo));
    }

    @Test
    void shouldThrowDomainExceptionAndKeepStateWhenAtualizarHasInvalidPlaca() {
        var veiculo = novoVeiculoValido();
        var antigo = Instant.parse("2026-01-02T10:00:00Z");
        var futuro = Instant.now().plus(1L, ChronoUnit.HOURS);
        var thrown = assertThrows(
                DomainException.class, () -> veiculo.atualizar("invalida", MODELO_NOVO, ANO_NOVO,
                        StatusVeiculo.A_VENDA, COR_NOVA, PRECO_NOVO, MARCA_NOVA, antigo, futuro
                        ));

        assertEquals(MSG_PLACA, thrown.getMessage());
        assertEquals(PLACA, veiculo.getPlaca());
        assertEquals(MODELO, veiculo.getModelo());
        assertEquals(ANO, veiculo.getAno());
    }

    @Test
    void shouldThrowDomainExceptionAndKeepStateWhenAtualizarHasInvalidAno() {
        var veiculo = novoVeiculoValido();

        var antigo = Instant.parse("2026-01-02T10:00:00Z");
        var futuro = Instant.now().plus(1L, ChronoUnit.HOURS);

        var thrown = assertThrows(
                DomainException.class, () -> veiculo.atualizar(PLACA_NOVA, MODELO_NOVO, "20X5",
                        StatusVeiculo.A_VENDA, COR_NOVA, PRECO_NOVO, MARCA_NOVA,
                        antigo, futuro));

        assertEquals(MSG_ANO, thrown.getMessage());
        assertEquals(PLACA, veiculo.getPlaca());
        assertEquals(MODELO, veiculo.getModelo());
        assertEquals(ANO, veiculo.getAno());
    }

    @Test
    void shouldThrowDomainExceptionAndKeepStateWhenAtualizarHasBlankModelo() {
        var veiculo = novoVeiculoValido();
        var antigo = Instant.parse("2026-01-02T10:00:00Z");
        var futuro = Instant.now().plus(1L, ChronoUnit.HOURS);

        var thrown = assertThrows(
                DomainException.class, () -> veiculo.atualizar(PLACA_NOVA, " ", ANO_NOVO,
                        StatusVeiculo.A_VENDA, COR_NOVA, PRECO_NOVO, MARCA_NOVA,
                        antigo, futuro));

        assertEquals(MSG_MODELO, thrown.getMessage());
        assertEquals(MODELO, veiculo.getModelo());
    }

    @Test
    void shouldThrowDomainExceptionWhenAtualizarHasNullModelo() {
        var veiculo = novoVeiculoValido();
        var antigo = Instant.parse("2026-01-02T10:00:00Z");
        var futuro = Instant.now().plus(1L, ChronoUnit.HOURS);

        var thrown = assertThrows(
                DomainException.class, () -> veiculo.atualizar(PLACA_NOVA, null, ANO_NOVO,
                        StatusVeiculo.A_VENDA, COR_NOVA, PRECO_NOVO, MARCA_NOVA,
                        antigo, futuro));

        assertEquals(MSG_MODELO, thrown.getMessage());
        assertEquals(MODELO, veiculo.getModelo());
    }

    @Test
    void shouldSetStatusToVendidoWhenVenderIsCalled() {
        var veiculo = novoVeiculoValido();

        veiculo.vender();

        assertEquals(StatusVeiculo.VENDIDO, veiculo.getStatusVeiculo());
    }

    @Test
    void shouldReturnTrueWhenPlacaIsSameIgnoringCaseInIsPlacaIgual() {
        assertTrue(novoVeiculoValido().isPlacaIgual("abc1d23"));
    }

    @Test
    void shouldReturnFalseWhenPlacaIsDifferentInIsPlacaIgual() {
        assertFalse(novoVeiculoValido().isPlacaIgual(PLACA_NOVA));
    }

    @Test
    void shouldReturnFalseWhenOutraPlacaIsNullInIsPlacaIgual() {
        assertFalse(novoVeiculoValido().isPlacaIgual(null));
    }

    @Test
    void shouldReturnModeloPlacaAndAnoWhenDescricaoIsCalled() {
        assertEquals("Corolla ABC1D23 (2024)", novoVeiculoValido().descricao());
    }

    @Test
    void shouldBeEqualAndShareHashCodeWhenPlacaIsSameAndOtherFieldsDiffer() {
        var veiculo = novoVeiculoValido();
        var outro = Veiculo.novoVeiculo(PLACA, MODELO_NOVO, ANO_NOVO, "Preto", new BigDecimal("1.00"), "Honda");

        assertEquals(veiculo, outro);
        assertEquals(veiculo.hashCode(), outro.hashCode());
    }

    @Test
    void shouldNotBeEqualWhenPlacaIsDifferent() {
        var veiculo = novoVeiculoValido();
        var outro = Veiculo.novoVeiculo(PLACA_NOVA, MODELO, ANO, COR, PRECO, MARCA);

        assertNotEquals(veiculo, outro);
    }

    @Test
    void shouldNotBeEqualWhenComparedWithNull() {
        assertNotEquals(novoVeiculoValido(), null);
    }

    @Test
    void shouldNotBeEqualWhenComparedWithDifferentType() {
        assertNotEquals(novoVeiculoValido(), PLACA);
    }

    private Veiculo novoVeiculoValido() {
        return Veiculo.novoVeiculo(PLACA, MODELO, ANO, COR, PRECO, MARCA);
    }
}