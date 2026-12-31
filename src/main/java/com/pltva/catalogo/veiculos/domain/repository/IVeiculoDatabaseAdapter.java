package com.pltva.catalogo.veiculos.domain.repository;

import com.pltva.catalogo.veiculos.domain.entity.Veiculo;

import java.util.Optional;

public interface IVeiculoDatabaseAdapter {

    Veiculo save(Veiculo veiculo);

    boolean existsByPlaca(String placa);

    Optional<Veiculo> findByPlaca(String placa);
}
