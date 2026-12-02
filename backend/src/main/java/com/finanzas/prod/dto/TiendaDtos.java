package com.finanzas.prod.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class TiendaDtos {

    public record TiendaCreateRequest(
            @NotBlank(message = "El nombre comercial es obligatorio")
            String nombreComercial,

            @NotBlank(message = "El giro de negocio es obligatorio")
            String giroNegocio,

            @NotBlank(message = "El RUC es obligatorio")
            @Pattern(regexp = "\\d{11}", message = "El RUC debe tener exactamente 11 dígitos")
            String rucComerciante,

            @NotBlank(message = "El DNI del comerciante es obligatorio")
            @Pattern(regexp = "\\d{8}", message = "El DNI debe tener exactamente 8 dígitos")
            String dniComerciante,

            @NotBlank(message = "La dirección es obligatoria")
            String direccion,

            @NotBlank(message = "El teléfono es obligatorio")
            String telefono,

            // Datos del usuario administrador de la tienda
            @NotBlank(message = "El nombre de usuario del administrador es obligatorio")
            @Size(min = 3, max = 50)
            String adminUsername,

            @NotBlank(message = "El correo del administrador es obligatorio")
            @Email(message = "Correo inválido")
            String adminEmail,

            @NotBlank(message = "La contraseña del administrador es obligatoria")
            @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
            String adminPassword,

            @NotBlank(message = "Los nombres del administrador son obligatorios")
            String adminNombres,

            @NotBlank(message = "Los apellidos del administrador son obligatorios")
            String adminApellidos
    ) {}

    public record TiendaUpdateRequest(
            @NotBlank(message = "El nombre comercial es obligatorio")
            String nombreComercial,

            @NotBlank(message = "El giro de negocio es obligatorio")
            String giroNegocio,

            @NotBlank(message = "La dirección es obligatoria")
            String direccion,

            @NotBlank(message = "El teléfono es obligatorio")
            String telefono
    ) {}

    public record EstadoRequest(Boolean estadoActivo) {}

    public record TiendaResponse(
            Integer idTienda,
            String nombreComercial,
            String giroNegocio,
            String rucComerciante,
            String dniComerciante,
            String direccion,
            String telefono,
            Boolean estadoActivo,
            Integer idUsuarioAdmin,
            String adminNombreCompleto,
            String adminEmail
    ) {}
}
