package com.example.hotelaria.bridge;

import java.math.BigDecimal;

public abstract class TipoReservaBridge {
    protected final PoliticaTarifa politicaTarifa;

    protected TipoReservaBridge(PoliticaTarifa politicaTarifa) {
        this.politicaTarifa = politicaTarifa;
    }

    public abstract BigDecimal calcularTotal(BigDecimal somaDiarias, BigDecimal somaServicos, long diarias);
}