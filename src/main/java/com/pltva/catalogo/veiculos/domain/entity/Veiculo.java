package com.pltva.catalogo.veiculos.domain.entity;

import com.pltva.catalogo.veiculos.domain.enums.StatusVeiculo;
import com.pltva.catalogo.veiculos.domain.exception.DomainException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

public class Veiculo {

    private String id;
    private String placa;
    private String modelo;
    private String ano;
    private StatusVeiculo statusVeiculo;
    private String cor;
    private BigDecimal preco;
    private String marca;
    private Instant dataCriacao;
    private Instant dataAtualizacao;
    private Long versao;

    private Veiculo(String id, String placa, String modelo, String ano, StatusVeiculo statusVeiculo,
                    String cor, BigDecimal preco, String marca, Instant dataCriacao, Instant dataAtualizacao,
                    Long versao) {

        validarModelo(modelo);
        validarAno(ano);
        validarPlaca(placa);
        this.id = id;
        this.placa = placa;
        this.modelo = modelo;
        this.ano = ano;
        this.statusVeiculo = statusVeiculo;
        this.cor = cor;
        this.preco = preco;
        this.marca = marca;
        this.dataCriacao = dataCriacao;
        this.dataAtualizacao = dataAtualizacao;
        this.versao = versao;
    }

    public static Veiculo novoVeiculo(String placa, String modelo, String ano,
                                      String cor, BigDecimal preco, String marca) {
        return new Veiculo(null, placa, modelo, ano, StatusVeiculo.A_VENDA, cor, preco, marca,
                Instant.now(), Instant.now(), null);
    }

    public static Veiculo veiculoExistente(
            String id, String placa, String modelo, String ano, StatusVeiculo statusVeiculo, String cor,
            BigDecimal preco, String marca, Instant dataCriacao, Instant dataAtualizacao, Long versao) {
        return new Veiculo(id, placa, modelo, ano, statusVeiculo, cor, preco, marca,
                dataCriacao, dataAtualizacao, versao);
    }

    public void atualizar(String placa, String modelo, String ano, StatusVeiculo statusVeiculo, String cor,
                          BigDecimal preco, String marca, Instant dataCriacao, Instant dataAtualizacao) {
        validarPlaca(placa);
        validarModelo(modelo);
        validarAno(ano);
        this.placa = placa;
        this.modelo = modelo;
        this.ano = ano;
        this.statusVeiculo = statusVeiculo;
        this.cor = cor;
        this.preco = preco;
        this.marca = marca;
        this.dataCriacao = dataCriacao;
        this.dataAtualizacao = dataAtualizacao;
    }

    public boolean isPlacaIgual(String outraPlaca) {
        return this.placa.equalsIgnoreCase(outraPlaca);
    }

    public void vender() {
        this.statusVeiculo = StatusVeiculo.VENDIDO;
    }

    public String descricao() {
        return String.format("%s %s (%s)", modelo, placa, ano);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Veiculo veiculo = (Veiculo) o;
        return Objects.equals(placa, veiculo.placa);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(placa);
    }

    public String getId() {
        return id;
    }

    public String getPlaca() {
        return placa;
    }

    public String getModelo() {
        return modelo;
    }

    public String getAno() {
        return ano;
    }

    public StatusVeiculo getStatusVeiculo() {
        return statusVeiculo;
    }

    public String getCor() {
        return cor;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public String getMarca() {
        return marca;
    }

    public Instant getDataCriacao() {
        return dataCriacao;
    }

    public Instant getDataAtualizacao() {
        return dataAtualizacao;
    }

    public Long getVersao() {
        return versao;
    }

    private void validarPlaca(String placa) {
        if (placa == null
                || !(placa.matches("[A-Z]{3}-\\d{4}") || placa.matches("[A-Z]{3}\\d[A-Z]\\d{2}"))) {
            throw new DomainException("Placa inválida. Formatos aceitos: ABC-1234 ou ABC1D23");
        }
    }

    private void validarAno(String ano) {
        if (ano == null || !ano.matches("\\d{4}")) {
            throw new DomainException("Ano inválido. Deve ter 4 dígitos.");
        }
    }

    private void validarModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            throw new DomainException("Modelo não pode ser vazio");
        }
    }
}
