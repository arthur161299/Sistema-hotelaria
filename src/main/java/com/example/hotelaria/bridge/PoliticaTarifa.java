package com.example.hotelaria.bridge;

import java.math.BigDecimal;

public interface PoliticaTarifa {
    BigDecimal calcularValor(BigDecimal valorDiarias, BigDecimal valorServicos, long dias);
}