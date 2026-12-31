package com.pltva.catalogo.veiculos.utils.veiculos;

import com.pltva.catalogo.veiculos.application.exception.RecursoDuplicadoException;
import com.pltva.catalogo.veiculos.domain.repository.IVeiculoDatabaseAdapter;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class VeiculoValidationsUtils {

    private final IVeiculoDatabaseAdapter veiculoDatabaseAdapter;

    public void validarVeiculoDuplicadoAoCriar(String placa) {
        if (veiculoDatabaseAdapter.existsByPlaca(placa)) {
            throw new RecursoDuplicadoException("Já existe um veículo com a placa informada");
        }
    }
}
