package com.finanzas.prod.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class ProductoDtos {

    public record ProductoRequest(
            @NotBlank(message = "El código es obligatorio")
            String codigo,

            @NotBlank(message = "El nombre es obligatorio")
            String nombre,

            String descripcion,
            String marca,
            String proveedor,

            @NotBlank(message = "La unidad de medida es obligatoria")
            String unidadMedida,

            String imagenUrl,

            @NotNull(message = "El precio al contado es obligatorio")
            @DecimalMin(value = "0.00", message = "El precio al contado no puede ser negativo")
            BigDecimal precioContado,

            @NotNull(message = "El precio a crédito es obligatorio")
            @DecimalMin(value = "0.01", message = "El precio a crédito debe ser mayor a 0")
            BigDecimal precioCredito,

            @NotNull Boolean permiteFinMes,
            @NotNull Boolean permiteCuotas,
            Boolean estadoActivo
    ) {}

    public record ProductoResponse(
            Integer idProducto,
            Integer idTienda,
            String nombreTienda,
            String codigo,
            String nombre,
            String descripcion,
            String marca,
            String proveedor,
            String unidadMedida,
            String imagenUrl,
            BigDecimal precioContado,
            BigDecimal precioCredito,
            Boolean permiteFinMes,
            Boolean permiteCuotas,
            Boolean estadoActivo
    ) {}
}
