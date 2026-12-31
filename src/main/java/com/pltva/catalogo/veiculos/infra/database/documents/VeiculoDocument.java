package com.pltva.catalogo.veiculos.infra.database.documents;

import com.pltva.catalogo.veiculos.domain.enums.StatusVeiculo;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.math.BigDecimal;
import java.time.Instant;

@Document(collection = "Veiculos")
@Getter
@NoArgsConstructor
public class VeiculoDocument {

    @Id
    private String id;

    @Field("placa")
    @Indexed(unique = true)
    private String placa;

    @Field("modelo")
    private String modelo;

    @Field("ano")
    private String ano;

    @Field("cor")
    private String cor;

    @Field("preco")
    private BigDecimal preco;

    @Field("marca")
    private String marca;

    @Field("statusVeiculo")
    private StatusVeiculo statusVeiculo;

    @Field("data_criacao")
    private Instant dataCriacao;

    @Field("data_atualizacao")
    private Instant dataAtualizacao;

    @Version
    @Field("versao")
    private Long versao;

    public VeiculoDocument(String id,
                           String placa,
                           String modelo,
                           String ano,
                           String cor,
                           BigDecimal preco,
                           String marca,
                           StatusVeiculo statusVeiculo,
                           Instant dataCriacao,
                           Instant dataAtualizacao,
                           Long versao) {
        this.id = id;
        this.placa = placa;
        this.modelo = modelo;
        this.ano = ano;
        this.cor = cor;
        this.preco = preco;
        this.marca = marca;
        this.statusVeiculo = statusVeiculo;
        this.dataCriacao = dataCriacao;
        this.dataAtualizacao = dataAtualizacao;
        this.versao = versao;
    }

    public VeiculoDocument(String placa,
                           String modelo,
                           String ano,
                           String cor,
                           BigDecimal preco,
                           String marca,
                           StatusVeiculo statusVeiculo,
                           Instant dataCriacao,
                           Instant dataAtualizacao) {
        this.placa = placa;
        this.modelo = modelo;
        this.ano = ano;
        this.cor = cor;
        this.preco = preco;
        this.marca = marca;
        this.statusVeiculo = statusVeiculo;
        this.dataCriacao = dataCriacao;
        this.dataAtualizacao = dataAtualizacao;
    }
}