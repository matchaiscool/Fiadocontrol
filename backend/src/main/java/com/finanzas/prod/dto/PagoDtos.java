package com.finanzas.prod.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class PagoDtos {

    public record PagoRequest(
            @NotNull(message = "El estado de cuenta es obligatorio") Integer idEstadoCuenta,
            @NotNull(message = "El monto es obligatorio") @DecimalMin("0.01") BigDecimal monto,
            @NotBlank(message = "El método de pago es obligatorio")
            @Pattern(regexp = "EFECTIVO|YAPE|PLIN|TRANSFERENCIA|TARJETA", message = "Método de pago inválido")
            String metodoPago,
            LocalDate fechaEvaluacion
    ) {}

    public record PagoResponse(
            Integer idPago,
            Integer idEstadoCuenta,
            String clienteNombre,
            String moneda,
            LocalDateTime fechaPago,
            Integer diasMora,
            BigDecimal montoMoraPagado,
            BigDecimal montoInteresPagado,
            BigDecimal montoCapitalPagado,
            BigDecimal montoTotalPagado,
            String metodoPago
    ) {}
}
