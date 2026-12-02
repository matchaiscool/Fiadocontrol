package com.finanzas.prod.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class FiadoDtos {

    public record ItemCompraRequest(
            @NotNull Integer idProducto,
            @NotNull @DecimalMin("0.01") BigDecimal cantidad
    ) {}

    public record FiadoRequest(
            @NotNull(message = "El cliente es obligatorio")
            Integer idCliente,

            @NotBlank(message = "La modalidad es obligatoria")
            @Pattern(regexp = "(?i)FIN_MES|CUOTAS_FRANCES", message = "La modalidad no es válida")
            String modalidadPago,

            @Min(1)
            Integer plazoMeses,

            BigDecimal montoDirecto,

            @Valid
            List<ItemCompraRequest> items,

            LocalDate fechaCompra,

            @DecimalMin(value = "1", message = "El tipo de cambio debe ser soles por dólar (1 o más)")
            BigDecimal tipoCambio // solo para clientes en USD
    ) {}

    public record CuotaResponse(
            Integer idCuota,
            Integer numeroCuota,
            LocalDate fechaVencimiento,
            BigDecimal saldoInicial,
            BigDecimal cuotaFija,
            BigDecimal interes,
            BigDecimal amortizacion,
            BigDecimal saldoFinal,
            String estado
    ) {}

    public record DetalleResponse(
            Integer idProducto,
            String codigoProducto,
            String nombreProducto,
            BigDecimal cantidad,
            BigDecimal precioUnitarioCredito,
            BigDecimal subtotal
    ) {}

    public record SimulacionResponse(
            Integer idCliente,
            String clienteNombre,
            String moneda,
            BigDecimal limiteCredito,
            BigDecimal saldoUtilizado,
            BigDecimal creditoDisponible,
            boolean excedeLimite,
            String modalidadPago,
            Integer plazoMeses,
            LocalDate fechaCompra,
            LocalDate fechaPagoCiclo,
            BigDecimal ted,
            BigDecimal tem,
            Integer diasGraciaTotal,
            BigDecimal montoPrincipal,
            BigDecimal montoCapitalizado,
            BigDecimal interesCompensatorioEstimado,
            BigDecimal cuotaConstante,
            BigDecimal totalEstimado,
            List<CuotaResponse> cronograma
    ) {}

    public record FiadoResponse(
            Integer idFiado,
            Integer idCliente,
            String clienteNombre,
            String clienteDni,
            String moneda,
            LocalDateTime fechaHoraCompra,
            String modalidadPago,
            Integer plazoMeses,
            BigDecimal montoPrincipal,
            Integer diasGraciaTotal,
            BigDecimal montoCapitalizado,
            BigDecimal tasaCompensatoriaAplicada,
            String estado,
            LocalDate fechaPagoCiclo,
            List<DetalleResponse> detalles,
            List<CuotaResponse> cronograma
    ) {}
}
