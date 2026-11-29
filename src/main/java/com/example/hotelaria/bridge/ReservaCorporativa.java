package com.example.hotelaria.bridge;

import java.math.BigDecimal;

public class ReservaCorporativa extends TipoReservaBridge {
    public ReservaCorporativa(PoliticaTarifa politicaTarifa) {
        super(politicaTarifa);
    }

    @Override
    public BigDecimal calcularTotal(BigDecimal valorDiarias, BigDecimal valorServicos, long dias) {
        BigDecimal subtotal = politicaTarifa.calcularValor(valorDiarias, valorServicos, dias);
        return subtotal.multiply(new BigDecimal("0.90")); // 10% de desconto corporativo
    }
}