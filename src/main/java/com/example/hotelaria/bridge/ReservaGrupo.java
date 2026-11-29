package com.example.hotelaria.bridge;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ReservaGrupo extends TipoReservaBridge {
    public ReservaGrupo(PoliticaTarifa politicaTarifa) {
        super(politicaTarifa);
    }

    @Override
    public BigDecimal calcularTotal(BigDecimal somaDiarias, BigDecimal somaServicos, long diarias) {
        BigDecimal subtotal = politicaTarifa.calcularValor(somaDiarias, somaServicos, diarias);
        return subtotal
                .multiply(new BigDecimal("0.95"))
                .setScale(2, RoundingMode.HALF_UP);
    }
}