package com.pltva.catalogo.veiculos.application.usecase;

import com.pltva.catalogo.veiculos.application.dto.CadastrarVeiculoRequest;
import com.pltva.catalogo.veiculos.application.dto.CadastrarVeiculoResponse;
import com.pltva.catalogo.veiculos.application.mapper.VeiculoMapper;
import com.pltva.catalogo.veiculos.domain.entity.Veiculo;
import com.pltva.catalogo.veiculos.domain.repository.IVeiculoDatabaseAdapter;
import com.pltva.catalogo.veiculos.domain.usecase.ICadastrarVeiculoUseCase;
import com.pltva.catalogo.veiculos.utils.veiculos.VeiculoValidationsUtils;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class CadastrarVeiculoUseCase implements ICadastrarVeiculoUseCase {

    private final IVeiculoDatabaseAdapter veiculoDatabaseAdapter;
    private final VeiculoValidationsUtils veiculoValidationsUtils;
    private final VeiculoMapper mapper;

    @Override
    public CadastrarVeiculoResponse execute(CadastrarVeiculoRequest request) {

        veiculoValidationsUtils.validarVeiculoDuplicadoAoCriar(request.placa());

        var novoVeiculo = Veiculo.novoVeiculo(request.placa(),
                request.modelo(),
                request.ano(),
                request.cor(),
                request.preco(),
                request.marca()
        );
        Veiculo veiculoSalvo = veiculoDatabaseAdapter.save(novoVeiculo);
        return mapper.toCadastrarVeiculoResponse(veiculoSalvo);
    }
}
