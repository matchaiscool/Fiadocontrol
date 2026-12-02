package com.finanzas.prod.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class EstadoCuentaDtos {

    /** Se indica el período (anio y mes) o una fechaCorte, de la que se toma el período. */
    public record GenerarRequest(
            @NotNull(message = "El cliente es obligatorio") Integer idCliente,
            @Min(2020) @Max(2100) Integer anio,
            @Min(1) @Max(12) Integer mes,
            LocalDate fechaCorte
    ) {}

    public record LineaResponse(
            Integer idFiado,
            Integer idCuota,
            String tipo, // FIN_MES | CUOTA
            LocalDate fechaCompra,
            String descripcion,
            BigDecimal importe,
            Integer diasTranscurridos,
            BigDecimal ted,
            BigDecimal interesCompensatorio,
            BigDecimal capital,
            BigDecimal subtotal
    ) {}

    public record EstadoCuentaResponse(Integer idEstadoCuenta, String nombreTienda,
            Integer idCliente,
            String clienteNombre,
            String clienteDni,
            String moneda,
            Integer periodoMes,
            Integer periodoAnio,
            LocalDate fechaCorte,
            LocalDate fechaPagoPactada,
            BigDecimal totalCapital,
            BigDecimal totalInteresCompensatorio,
            BigDecimal totalInteresMoratorio,
            BigDecimal montoTotalExigible,
            String estado,
            List<LineaResponse> lineas
    ) {}

    public record EvaluacionResponse(
            Integer idEstadoCuenta,
            String moneda,
            LocalDate fechaPagoPactada,
            LocalDate fechaEvaluacion,
            Integer diasMora,
            BigDecimal tedMora,
            BigDecimal saldoVencido,
            BigDecimal interesMoratorio,
            BigDecimal interesCompensatorio,
            BigDecimal capital,
            BigDecimal totalExigible
    ) {}
}
