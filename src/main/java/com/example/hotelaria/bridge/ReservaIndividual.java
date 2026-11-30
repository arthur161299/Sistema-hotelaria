package com.example.hotelaria.bridge;

import java.math.BigDecimal;

public class ReservaIndividual extends TipoReservaBridge {
    public ReservaIndividual(PoliticaTarifa politicaTarifa) {
        super(politicaTarifa);
    }

    @Override
    public BigDecimal calcularTotal(BigDecimal somaDiarias, BigDecimal somaServicos, long diarias) {
        return politicaTarifa.calcularValor(somaDiarias, somaServicos, diarias);
    }
}