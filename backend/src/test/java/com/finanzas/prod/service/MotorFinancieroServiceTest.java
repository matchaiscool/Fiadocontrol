package com.finanzas.prod.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MotorFinancieroServiceTest {

    private final MotorFinancieroService motor = new MotorFinancieroService();

    @Test
    void juegoDeDatos1_cuotasPreCorte_exactoAlCentavo() {
        BigDecimal ted = motor.calcularTED("NOMINAL", "ANUAL", 1, new BigDecimal("0.24"));
        BigDecimal tem = motor.calcularTEM(ted);

        assertEquals(new BigDecimal("0.0006667"), ted);
        assertEquals(new BigDecimal("0.0201955"), tem);

        var res = motor.simularCuotasFrances(
                new BigDecimal("900.00"), ted, tem, 3,
                LocalDate.of(2026, 9, 15), 20, 26
        );

        assertEquals(11, res.diasGraciaTotal());
        assertEquals(LocalDate.of(2026, 9, 26), res.fechaPagoCiclo());
        assertEquals(new BigDecimal("906.62"), res.montoCapitalizado());
        assertEquals(new BigDecimal("314.52"), res.cuotaConstante());

        assertEquals(3, res.cronograma().size());
        // Cuota 1
        assertEquals(new BigDecimal("18.31"), res.cronograma().get(0).interes());
        assertEquals(new BigDecimal("296.21"), res.cronograma().get(0).amortizacion());
        assertEquals(new BigDecimal("610.41"), res.cronograma().get(0).saldoFinal());
        // Cuota 2
        assertEquals(new BigDecimal("12.33"), res.cronograma().get(1).interes());
        assertEquals(new BigDecimal("302.19"), res.cronograma().get(1).amortizacion());
        assertEquals(new BigDecimal("308.22"), res.cronograma().get(1).saldoFinal());
        // Cuota 3 (ajustada)
        assertEquals(new BigDecimal("6.22"), res.cronograma().get(2).interes());
        assertEquals(new BigDecimal("308.22"), res.cronograma().get(2).amortizacion());
        assertEquals(new BigDecimal("314.44"), res.cronograma().get(2).cuotaFija());
        assertEquals(new BigDecimal("0.00"), res.cronograma().get(2).saldoFinal());
    }

    @Test
    void juegoDeDatos2_cuotasPostCorte_exactoAlCentavo() {
        BigDecimal ted = motor.calcularTED("NOMINAL", "ANUAL", 1, new BigDecimal("0.24"));
        BigDecimal tem = motor.calcularTEM(ted);

        var res = motor.simularCuotasFrances(
                new BigDecimal("1200.00"), ted, tem, 2,
                LocalDate.of(2026, 9, 22), 20, 26
        );

        assertEquals(34, res.diasGraciaTotal());
        assertEquals(LocalDate.of(2026, 10, 26), res.fechaPagoCiclo());
        assertEquals(new BigDecimal("1227.51"), res.montoCapitalizado());
        assertEquals(new BigDecimal("632.40"), res.cuotaConstante());

        // Cuota 1
        assertEquals(new BigDecimal("24.79"), res.cronograma().get(0).interes());
        assertEquals(new BigDecimal("607.61"), res.cronograma().get(0).amortizacion());
        assertEquals(new BigDecimal("619.90"), res.cronograma().get(0).saldoFinal());
        // Cuota 2 (ajustada)
        assertEquals(new BigDecimal("12.52"), res.cronograma().get(1).interes());
        assertEquals(new BigDecimal("619.90"), res.cronograma().get(1).amortizacion());
        assertEquals(new BigDecimal("632.42"), res.cronograma().get(1).cuotaFija());
        assertEquals(new BigDecimal("0.00"), res.cronograma().get(1).saldoFinal());
    }

    @Test
    void juegoDeDatos3_finDeMesYMora_exactoAlCentavo() {
        BigDecimal ted = motor.calcularTED("EFECTIVA", "ANUAL", 1, new BigDecimal("0.30"));
        BigDecimal tedMora = motor.calcularTED("NOMINAL", "ANUAL", 1, new BigDecimal("0.12"));

        assertEquals(new BigDecimal("0.0007290"), ted);
        assertEquals(new BigDecimal("0.0003333"), tedMora);

        var finMes = motor.simularFinMes(
                new BigDecimal("500.00"), ted,
                LocalDate.of(2026, 9, 10), 20, 26
        );

        assertEquals(16, finMes.diasTranscurridos());
        assertEquals(new BigDecimal("5.86"), finMes.interesCompensatorio());
        assertEquals(new BigDecimal("505.86"), finMes.totalExigible());

        int diasMora = motor.calcularDias30_360(LocalDate.of(2026, 9, 26), LocalDate.of(2026, 10, 6));
        assertEquals(10, diasMora);

        BigDecimal interesMora = motor.calcularInteresCompuesto(finMes.totalExigible(), tedMora, diasMora);
        assertEquals(new BigDecimal("1.69"), interesMora);

        BigDecimal totalPagar = finMes.totalExigible().add(interesMora);
        assertEquals(new BigDecimal("507.55"), totalPagar);
    }
}
