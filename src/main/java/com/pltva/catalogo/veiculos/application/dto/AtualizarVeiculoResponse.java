package com.pltva.catalogo.veiculos.application.dto;

import com.pltva.catalogo.veiculos.domain.enums.StatusVeiculo;

import java.math.BigDecimal;
import java.time.Instant;

public record AtualizarVeiculoResponse(
        String placa,
        String modelo,
        String ano,
        String cor,
        BigDecimal preco,
        String marca,
        StatusVeiculo statusVeiculo,
        Instant dataCriacao,
        Instant dataAtualizacao
) { }