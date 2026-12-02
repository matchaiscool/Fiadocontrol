package com.finanzas.prod.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public class ClienteDtos {

    public record UsuarioDisponible(Integer idUsuario, String nombres, String apellidos, String email) {}

    public record ClienteRequest(
            Integer idUsuario, // usuario existente; si es null se crea uno nuevo

            @NotBlank(message = "Los nombres son obligatorios")
            String nombres,

            @NotBlank(message = "Los apellidos son obligatorios")
            String apellidos,

            @NotBlank(message = "El DNI es obligatorio")
            @Pattern(regexp = "\\d{8}", message = "El DNI debe tener 8 dígitos")
            String dni,

            @NotBlank(message = "La dirección es obligatoria")
            String direccion,

            @NotBlank(message = "El teléfono es obligatorio")
            String telefono,

            @Email(message = "Correo inválido")
            String email,

            String password,

            @Pattern(regexp = "PEN|USD", message = "La moneda debe ser PEN o USD")
            String moneda,

            @NotNull(message = "El límite de crédito es obligatorio")
            @DecimalMin(value = "1.00", message = "El límite de crédito debe ser mayor a 0")
            BigDecimal limiteCredito,

            @NotNull(message = "El plazo máximo en meses es obligatorio")
            @Min(value = 1, message = "El plazo mínimo es 1 mes")
            Integer maxMeses,

            @NotBlank(message = "El tipo de tasa compensatoria es obligatorio")
            @Pattern(regexp = "NOMINAL|EFECTIVA")
            String tipoTasa,

            @NotBlank(message = "El período de tasa compensatoria es obligatorio")
            @Pattern(regexp = "ANUAL|MENSUAL")
            String periodoTasa,

            @NotNull @Min(1)
            Integer capitalizacionDias,

            @NotNull(message = "La tasa compensatoria es obligatoria")
            @DecimalMin(value = "0.00000001", message = "La tasa compensatoria debe ser mayor a 0")
            BigDecimal tasaCompensatoria,

            @NotNull(message = "La tasa moratoria es obligatoria")
            @DecimalMin(value = "0.00000000", message = "La tasa moratoria no puede ser negativa")
            BigDecimal tasaMoratoria,

            @Pattern(regexp = "NOMINAL|EFECTIVA")
            String tipoTasaMora,

            @Pattern(regexp = "ANUAL|MENSUAL")
            String periodoTasaMora,

            @Min(1)
            Integer capitalizacionDiasMora,

            @NotNull @Min(1) @Max(30)
            Integer diaCorte,

            @NotNull @Min(1) @Max(30)
            Integer diaPago,

            Boolean estadoActivo
    ) {}

    public record ClienteResponse(
            Integer idCliente,
            Integer idUsuario,
            Integer idTienda,
            String nombreTienda,
            String nombres,
            String apellidos,
            String dni,
            String direccion,
            String telefono,
            String email,
            String moneda,
            BigDecimal limiteCredito,
            BigDecimal saldoUtilizado,
            BigDecimal creditoDisponible,
            Integer maxMeses,
            String tipoTasa,
            String periodoTasa,
            Integer capitalizacionDias,
            BigDecimal tasaCompensatoria,
            BigDecimal tasaMoratoria,
            String tipoTasaMora,
            String periodoTasaMora,
            Integer capitalizacionDiasMora,
            Integer diaCorte,
            Integer diaPago,
            Boolean estadoActivo
    ) {}
}
