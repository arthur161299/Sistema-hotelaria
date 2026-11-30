package com.example.hotelaria.bridge;

import java.math.BigDecimal;

public class ReservaComum extends TipoReservaBridge {
    public ReservaComum(PoliticaTarifa politicaTarifa) {
        super(politicaTarifa);
    }

    @Override
    public BigDecimal calcularTotal(BigDecimal valorDiarias, BigDecimal valorServicos, long dias) {
        return politicaTarifa.calcularValor(valorDiarias, valorServicos, dias);
    }
}