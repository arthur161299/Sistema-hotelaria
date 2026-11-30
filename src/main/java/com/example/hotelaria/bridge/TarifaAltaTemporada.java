package com.example.hotelaria.bridge;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class TarifaAltaTemporada implements PoliticaTarifa {
    @Override
    public BigDecimal calcularValor(BigDecimal somaDiarias, BigDecimal somaServicos, long diarias) {
        BigDecimal totalDiarias = somaDiarias
                .multiply(BigDecimal.valueOf(diarias))
                .multiply(new BigDecimal("1.20"));

        return totalDiarias
                .add(somaServicos)
                .setScale(2, RoundingMode.HALF_UP);
    }
}