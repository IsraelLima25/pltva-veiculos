package com.pltva.catalogo.veiculos.domain.usecase;

import com.pltva.catalogo.veiculos.application.dto.CadastrarVeiculoRequest;
import com.pltva.catalogo.veiculos.application.dto.CadastrarVeiculoResponse;

public interface ICadastrarVeiculoUseCase {

    CadastrarVeiculoResponse execute(CadastrarVeiculoRequest request);
}
