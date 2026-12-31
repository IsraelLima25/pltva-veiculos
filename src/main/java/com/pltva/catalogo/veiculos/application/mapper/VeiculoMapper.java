package com.pltva.catalogo.veiculos.application.mapper;

import com.pltva.catalogo.veiculos.application.dto.CadastrarVeiculoResponse;
import com.pltva.catalogo.veiculos.domain.entity.Veiculo;
import com.pltva.catalogo.veiculos.infra.database.documents.VeiculoDocument;
import org.springframework.stereotype.Component;

@Component
public class VeiculoMapper {
    public CadastrarVeiculoResponse toCadastrarVeiculoResponse(Veiculo veiculoSalvo) {
        return new CadastrarVeiculoResponse(
                veiculoSalvo.getPlaca(),
                veiculoSalvo.getModelo(),
                veiculoSalvo.getAno(),
                veiculoSalvo.getCor(),
                veiculoSalvo.getPreco(),
                veiculoSalvo.getMarca(),
                veiculoSalvo.getStatusVeiculo(),
                veiculoSalvo.getDataCriacao(),
                veiculoSalvo.getDataAtualizacao()
        );
    }

    public Veiculo toVeiculoDomain(VeiculoDocument documento) {
        return Veiculo.veiculoExistente(
                documento.getId(),
                documento.getPlaca(),
                documento.getModelo(),
                documento.getAno(),
                documento.getStatusVeiculo(),
                documento.getCor(),
                documento.getPreco(),
                documento.getMarca(),
                documento.getDataCriacao(),
                documento.getDataAtualizacao()
        );
    }

    public VeiculoDocument toVeiculoDocument(Veiculo veiculo) {
        return new VeiculoDocument(veiculo.getId(),
                veiculo.getPlaca(),
                veiculo.getModelo(),
                veiculo.getAno(),
                veiculo.getCor(),
                veiculo.getPreco(),
                veiculo.getMarca(),
                veiculo.getStatusVeiculo(),
                veiculo.getDataCriacao(),
                veiculo.getDataAtualizacao()
        );
    }
}