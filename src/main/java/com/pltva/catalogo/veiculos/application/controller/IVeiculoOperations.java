package com.pltva.catalogo.veiculos.application.controller;

import com.pltva.catalogo.veiculos.application.dto.CadastrarVeiculoRequest;
import com.pltva.catalogo.veiculos.application.dto.CadastrarVeiculoResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

public sealed interface IVeiculoOperations permits VeiculoController {

    @PostMapping
    ResponseEntity<CadastrarVeiculoResponse> cadastrarVeiculo(@Valid @RequestBody CadastrarVeiculoRequest request);

}
