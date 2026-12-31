package com.pltva.catalogo.veiculos.application.usecase;

import com.pltva.catalogo.veiculos.application.dto.AtualizarVeiculoRequest;
import com.pltva.catalogo.veiculos.application.dto.AtualizarVeiculoResponse;
import com.pltva.catalogo.veiculos.application.exception.ConflitoException;
import com.pltva.catalogo.veiculos.application.exception.RecursoDuplicadoException;
import com.pltva.catalogo.veiculos.application.exception.RecursoNaoEncontradoException;
import com.pltva.catalogo.veiculos.application.mapper.VeiculoMapper;
import com.pltva.catalogo.veiculos.domain.entity.Veiculo;
import com.pltva.catalogo.veiculos.domain.repository.IVeiculoDatabaseAdapter;
import com.pltva.catalogo.veiculos.domain.usecase.IAtualizarVeiculoUseCase;
import lombok.AllArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@AllArgsConstructor
public class AtualizarVeiculoUseCase implements IAtualizarVeiculoUseCase {

    private final IVeiculoDatabaseAdapter veiculoDatabaseAdapter;
    private final VeiculoMapper mapper;

    @Override
    public AtualizarVeiculoResponse execute(String placa, AtualizarVeiculoRequest request) {

        var veiculo = veiculoDatabaseAdapter.findByPlaca(placa)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veículo não encontrado"));

        veiculo.atualizar(placa, request.modelo(), request.ano(), request.statusVeiculo(),
                request.cor(), request.preco(), request.marca(),
                veiculo.getDataCriacao(), Instant.now());

        try{
            Veiculo veiculoAtualizado = veiculoDatabaseAdapter.save(veiculo);
            return mapper.toAtualizarVeiculoResponse(veiculoAtualizado);
        }catch (OptimisticLockingFailureException optimisticLockingFailureException){
            throw new ConflitoException("O veículo foi alterado por outra requisição. Consulte e tente novamente");
        }catch (DuplicateKeyException exception) {
            throw new RecursoDuplicadoException("Já existe um veículo com a placa informada");
        }
    }
}
