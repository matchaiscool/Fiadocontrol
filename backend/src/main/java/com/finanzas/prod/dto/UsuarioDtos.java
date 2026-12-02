package com.finanzas.prod.dto;

import com.finanzas.prod.model.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class UsuarioDtos {

    public record UsuarioCreateRequest(
            @NotBlank(message = "Los nombres son obligatorios")
            String nombres,

            @NotBlank(message = "Los apellidos son obligatorios")
            String apellidos,

            @NotBlank(message = "El correo electrónico es obligatorio")
            @Email(message = "Formato de correo inválido")
            String email,

            String username,

            @NotBlank(message = "La contraseña es obligatoria")
            @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
            String password,

            @NotNull(message = "El rol es obligatorio")
            Rol rol,

            String telefono,

            Boolean estadoActivo
    ) {}

    public record UsuarioEstadoRequest(Boolean estadoActivo) {}

    public record UsuarioResponse(
            Integer idUsuario,
            String username,
            String email,
            Rol rol,
            String nombres,
            String apellidos,
            String telefono,
            Boolean estadoActivo,
            LocalDateTime fechaCreacion
    ) {}
}
