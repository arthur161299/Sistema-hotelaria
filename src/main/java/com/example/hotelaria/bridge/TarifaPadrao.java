package com.example.hotelaria.bridge;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class TarifaPadrao implements PoliticaTarifa {
    @Override
    public BigDecimal calcularValor(BigDecimal somaDiarias, BigDecimal somaServicos, long diarias) {
        return somaDiarias
                .multiply(BigDecimal.valueOf(diarias))
                .add(somaServicos)
                .setScale(2, RoundingMode.HALF_UP);
    }
}