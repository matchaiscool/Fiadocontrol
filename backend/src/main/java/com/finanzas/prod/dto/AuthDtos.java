package com.finanzas.prod.dto;

import com.finanzas.prod.model.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AuthDtos {

    public record LoginRequest(
            @NotBlank(message = "El correo electrónico es obligatorio")
            @Email(message = "Formato de correo inválido")
            String email,

            @NotBlank(message = "La contraseña es obligatoria")
            String password
    ) {}

    public record RegisterRequest(
            @NotBlank(message = "El nombre de usuario es obligatorio")
            @Size(min = 3, max = 50)
            String username,

            @NotBlank(message = "El correo electrónico es obligatorio")
            @Email(message = "Formato de correo inválido")
            String email,

            @NotBlank(message = "La contraseña es obligatoria")
            @Size(min = 6, max = 100)
            String password,

            @NotBlank(message = "Los nombres son obligatorios")
            String nombres,

            @NotBlank(message = "Los apellidos son obligatorios")
            String apellidos,

            String telefono
    ) {}

    public record UserProfileDto(
            Integer idUsuario,
            String username,
            String email,
            Rol rol,
            Integer idTienda,
            String nombreTienda,
            String nombres,
            String apellidos,
            String telefono,
            Boolean estadoActivo
    ) {}

    public record AuthResponse(
            String token,
            UserProfileDto usuario
    ) {}
}
