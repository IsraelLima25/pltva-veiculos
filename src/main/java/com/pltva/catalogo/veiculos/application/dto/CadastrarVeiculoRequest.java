package com.pltva.catalogo.veiculos.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CadastrarVeiculoRequest(
        @NotBlank
        String placa,
        @NotBlank
        String modelo,
        @NotBlank
        String ano,
        @NotBlank
        String cor,
        @NotNull
        @Positive
        BigDecimal preco,
        @NotBlank
        String marca
) { }