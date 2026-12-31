package com.pltva.catalogo.veiculos.application.controller;

import com.pltva.catalogo.veiculos.application.dto.CadastrarVeiculoRequest;
import com.pltva.catalogo.veiculos.application.dto.CadastrarVeiculoResponse;
import com.pltva.catalogo.veiculos.domain.usecase.ICadastrarVeiculoUseCase;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/veiculos")
@AllArgsConstructor
public final class VeiculoController implements IVeiculoOperations {

    private final ICadastrarVeiculoUseCase cadastrarVeiculoUseCase;

    @Override
    public ResponseEntity<CadastrarVeiculoResponse> cadastrarVeiculo(CadastrarVeiculoRequest request) {
        CadastrarVeiculoResponse response = cadastrarVeiculoUseCase.execute(request);
        URI location = URI.create("/api/v1/veiculos/" + response.placa());
        return ResponseEntity.created(location).body(response);
    }
}
