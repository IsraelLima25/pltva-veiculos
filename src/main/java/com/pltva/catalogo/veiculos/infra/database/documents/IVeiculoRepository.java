package com.pltva.catalogo.veiculos.infra.database.documents;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface IVeiculoRepository extends MongoRepository<VeiculoDocument, String> {

    Optional<VeiculoDocument> findByPlaca(String placa);

    boolean existsByPlaca(String placa);
}
