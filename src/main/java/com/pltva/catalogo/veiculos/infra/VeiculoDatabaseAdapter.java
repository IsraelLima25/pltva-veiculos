package com.pltva.catalogo.veiculos.infra;

import com.pltva.catalogo.veiculos.application.mapper.VeiculoMapper;
import com.pltva.catalogo.veiculos.domain.entity.Veiculo;
import com.pltva.catalogo.veiculos.domain.repository.IVeiculoDatabaseAdapter;
import com.pltva.catalogo.veiculos.infra.database.documents.IVeiculoRepository;
import com.pltva.catalogo.veiculos.infra.database.documents.VeiculoDocument;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@AllArgsConstructor
public class VeiculoDatabaseAdapter implements IVeiculoDatabaseAdapter {

    private final IVeiculoRepository repository;
    private final VeiculoMapper mapper;

    @Override
    public Veiculo save(Veiculo veiculo) {
        VeiculoDocument documentoVeiculoSalvo = repository.save(mapper.toVeiculoDocument(veiculo));
        return mapper.toVeiculoDomain(documentoVeiculoSalvo);
    }

    @Override
    public boolean existsByPlaca(String placa) {
        return repository.existsByPlaca(placa);
    }

    @Override
    public Optional<Veiculo> findByPlaca(String placa) {
        return repository.findByPlaca(placa)
                .map(mapper::toVeiculoDomain);
    }
}
