package com.finanzas.prod.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class DashboardDtos {

    public record MovimientoResponse(
            LocalDateTime fecha,
            String tipo, // COMPRA | PAGO
            String clienteNombre,
            String moneda,
            BigDecimal monto
    ) {}

    public record DashboardResponse(
            long clientesRegistrados,
            long creditosActivos,
            long cuentasVencidas,
            List<MovimientoResponse> ultimosMovimientos
    ) {}
}
