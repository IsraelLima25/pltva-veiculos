package com.pltva.catalogo.veiculos.domain.usecase;

import com.pltva.catalogo.veiculos.application.dto.AtualizarVeiculoRequest;
import com.pltva.catalogo.veiculos.application.dto.AtualizarVeiculoResponse;

public interface IAtualizarVeiculoUseCase {

    AtualizarVeiculoResponse execute(String placa, AtualizarVeiculoRequest request);
}
