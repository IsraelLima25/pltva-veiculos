package com.pltva.catalogo.veiculos.application.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FieldError {

    private String campo;
    private String mensagem;
}
