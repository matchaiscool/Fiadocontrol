package com.finanzas.prod.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Service
public class MotorFinancieroService {

    public static final int SCALE_TASA = 7;
    public static final int SCALE_MONEDA = 2;
    private static final MathContext MC = MathContext.DECIMAL128;

    public record CicloResult(
            boolean preCorte,
            LocalDate fechaCorteCiclo,
            LocalDate fechaPagoCiclo,
            int diasComerciales
    ) {}

    public record CuotaSimulada(
            int numeroCuota,
            LocalDate fechaVencimiento,
            BigDecimal saldoInicial,
            BigDecimal interes,
            BigDecimal amortizacion,
            BigDecimal cuotaFija,
            BigDecimal saldoFinal
    ) {}

    public record SimulacionCuotasResult(
            BigDecimal ted,
            BigDecimal tem,
            int diasGraciaTotal,
            LocalDate fechaPagoCiclo,
            BigDecimal montoPrincipal,
            BigDecimal montoCapitalizado,
            BigDecimal cuotaConstante,
            BigDecimal totalIntereses,
            BigDecimal totalAPagar,
            List<CuotaSimulada> cronograma
    ) {}

    public record SimulacionFinMesResult(
            BigDecimal ted,
            int diasTranscurridos,
            LocalDate fechaPagoCiclo,
            BigDecimal montoPrincipal,
            BigDecimal interesCompensatorio,
            BigDecimal totalExigible
    ) {}

    /**
     * Convierte una tasa nominal o efectiva a Tasa Efectiva Diaria (TED) con 7 decimales (HALF_UP).
     * Base comercial: año 360 días, mes 30 días.
     */
    public BigDecimal calcularTED(String tipoTasa, String periodoTasa, int capitalizacionDias, BigDecimal tasa) {
        double r = tasa.doubleValue();
        double tedDouble;

        if ("EFECTIVA".equalsIgnoreCase(tipoTasa)) {
            if ("ANUAL".equalsIgnoreCase(periodoTasa)) {
                tedDouble = Math.pow(1.0 + r, 1.0 / 360.0) - 1.0;
            } else {
                tedDouble = Math.pow(1.0 + r, 1.0 / 30.0) - 1.0;
            }
        } else {
            // NOMINAL
            int diasPeriodo = "ANUAL".equalsIgnoreCase(periodoTasa) ? 360 : 30;
            double m = (double) diasPeriodo / Math.max(1, capitalizacionDias);
            double tasaPorCap = r / m;
            if (capitalizacionDias == 1) {
                tedDouble = tasaPorCap;
            } else {
                // Convertir tasa efectiva del período de capitalización a TED
                tedDouble = Math.pow(1.0 + tasaPorCap, 1.0 / capitalizacionDias) - 1.0;
            }
        }

        return BigDecimal.valueOf(tedDouble).setScale(SCALE_TASA, RoundingMode.HALF_UP);
    }

    /**
     * Calcula TEM (30 días) a partir de TED (ya redondeada a 7 decimales), redondeada a 7 decimales.
     */
    public BigDecimal calcularTEM(BigDecimal ted) {
        double temDouble = Math.pow(1.0 + ted.doubleValue(), 30) - 1.0;
        return BigDecimal.valueOf(temDouble).setScale(SCALE_TASA, RoundingMode.HALF_UP);
    }

    /**
     * Convención comercial 30/360 para conteo de días entre dos fechas.
     */
    public int calcularDias30_360(LocalDate desde, LocalDate hasta) {
        int d1 = Math.min(desde.getDayOfMonth(), 30);
        int d2 = Math.min(hasta.getDayOfMonth(), 30);
        return (hasta.getYear() - desde.getYear()) * 360
                + (hasta.getMonthValue() - desde.getMonthValue()) * 30
                + (d2 - d1);
    }

    /**
     * Determina el ciclo de facturación (pre-corte vs post-corte) y la fecha límite de pago del ciclo.
     */
    public CicloResult evaluarCiclo(LocalDate fechaCompra, int diaCorte, int diaPago) {
        LocalDate fechaCorteActual = fechaEnMes(fechaCompra.getYear(), fechaCompra.getMonthValue(), diaCorte);
        boolean preCorte = !fechaCompra.isAfter(fechaCorteActual);

        YearMonth ymPago = preCorte
                ? YearMonth.from(fechaCompra)
                : YearMonth.from(fechaCompra).plusMonths(1);

        LocalDate fechaPagoCiclo = fechaEnMes(ymPago.getYear(), ymPago.getMonthValue(), diaPago);
        int dias = calcularDias30_360(fechaCompra, fechaPagoCiclo);
        return new CicloResult(preCorte, fechaCorteActual, fechaPagoCiclo, dias);
    }

    /**
     * Modalidad FIN_MES (US07): I_c = P_0 * [(1 + TED)^d - 1]
     */
    public SimulacionFinMesResult simularFinMes(BigDecimal p0, BigDecimal ted, LocalDate fechaCompra, int diaCorte, int diaPago) {
        CicloResult ciclo = evaluarCiclo(fechaCompra, diaCorte, diaPago);
        BigDecimal interes = calcularInteresCompuesto(p0, ted, ciclo.diasComerciales());
        BigDecimal total = p0.add(interes).setScale(SCALE_MONEDA, RoundingMode.HALF_UP);
        return new SimulacionFinMesResult(ted, ciclo.diasComerciales(), ciclo.fechaPagoCiclo(),
                p0.setScale(SCALE_MONEDA, RoundingMode.HALF_UP), interes, total);
    }

    /**
     * Calcula interés compuesto para d días: monto * [(1 + ted)^d - 1] a 2 decimales.
     */
    public BigDecimal calcularInteresCompuesto(BigDecimal monto, BigDecimal ted, int dias) {
        if (dias <= 0) {
            return BigDecimal.ZERO.setScale(SCALE_MONEDA, RoundingMode.HALF_UP);
        }
        BigDecimal factor = BigDecimal.ONE.add(ted).pow(dias, MC).subtract(BigDecimal.ONE, MC);
        return monto.multiply(factor, MC).setScale(SCALE_MONEDA, RoundingMode.HALF_UP);
    }

    /**
     * Modalidad CUOTAS_FRANCES (US06): Gracia total capitalizable + Método Francés vencido ordinario.
     */
    public SimulacionCuotasResult simularCuotasFrances(
            BigDecimal p0, BigDecimal ted, BigDecimal tem, int plazoMeses,
            LocalDate fechaCompra, int diaCorte, int diaPago) {

        CicloResult ciclo = evaluarCiclo(fechaCompra, diaCorte, diaPago);
        int dg = ciclo.diasComerciales();

        // P_cap = P_0 * (1 + TED)^dg
        BigDecimal factorGracia = BigDecimal.ONE.add(ted).pow(dg, MC);
        BigDecimal pCap = p0.multiply(factorGracia, MC).setScale(SCALE_MONEDA, RoundingMode.HALF_UP);

        // Cuota fija C = P_cap * [TEM * (1 + TEM)^N] / [(1 + TEM)^N - 1]
        BigDecimal onePlusTemPowN = BigDecimal.ONE.add(tem).pow(plazoMeses, MC);
        BigDecimal numerador = tem.multiply(onePlusTemPowN, MC);
        BigDecimal denominador = onePlusTemPowN.subtract(BigDecimal.ONE, MC);
        BigDecimal cuotaConstante = pCap.multiply(numerador.divide(denominador, MC), MC)
                .setScale(SCALE_MONEDA, RoundingMode.HALF_UP);

        List<CuotaSimulada> cronograma = new ArrayList<>();
        BigDecimal saldo = pCap;
        BigDecimal totalIntereses = BigDecimal.ZERO;
        BigDecimal totalAPagar = BigDecimal.ZERO;

        for (int k = 1; k <= plazoMeses; k++) {
            YearMonth ymVenc = YearMonth.from(ciclo.fechaPagoCiclo()).plusMonths(k);
            LocalDate fechaVenc = fechaEnMes(ymVenc.getYear(), ymVenc.getMonthValue(), diaPago);

            BigDecimal interes = saldo.multiply(tem, MC).setScale(SCALE_MONEDA, RoundingMode.HALF_UP);
            BigDecimal amortizacion;
            BigDecimal cuotaMes;
            BigDecimal saldoFinal;

            if (k < plazoMeses) {
                cuotaMes = cuotaConstante;
                amortizacion = cuotaMes.subtract(interes).setScale(SCALE_MONEDA, RoundingMode.HALF_UP);
                saldoFinal = saldo.subtract(amortizacion).setScale(SCALE_MONEDA, RoundingMode.HALF_UP);
            } else {
                // Ajuste final en la última cuota para garantizar S_N = 0.00
                amortizacion = saldo;
                cuotaMes = amortizacion.add(interes).setScale(SCALE_MONEDA, RoundingMode.HALF_UP);
                saldoFinal = BigDecimal.ZERO.setScale(SCALE_MONEDA, RoundingMode.HALF_UP);
            }

            cronograma.add(new CuotaSimulada(k, fechaVenc, saldo, interes, amortizacion, cuotaMes, saldoFinal));
            totalIntereses = totalIntereses.add(interes);
            totalAPagar = totalAPagar.add(cuotaMes);
            saldo = saldoFinal;
        }

        return new SimulacionCuotasResult(
                ted, tem, dg, ciclo.fechaPagoCiclo(),
                p0.setScale(SCALE_MONEDA, RoundingMode.HALF_UP),
                pCap, cuotaConstante,
                totalIntereses.setScale(SCALE_MONEDA, RoundingMode.HALF_UP),
                totalAPagar.setScale(SCALE_MONEDA, RoundingMode.HALF_UP),
                cronograma
        );
    }

    private LocalDate fechaEnMes(int year, int month, int dia) {
        YearMonth ym = YearMonth.of(year, month);
        return ym.atDay(Math.min(dia, ym.lengthOfMonth()));
    }
}
