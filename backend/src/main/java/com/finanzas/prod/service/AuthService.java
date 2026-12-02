package com.finanzas.prod.service;

import com.finanzas.prod.dto.AuthDtos.*;
import com.finanzas.prod.exception.BusinessException;
import com.finanzas.prod.exception.ResourceNotFoundException;
import com.finanzas.prod.model.Rol;
import com.finanzas.prod.model.Tienda;
import com.finanzas.prod.model.Usuario;
import com.finanzas.prod.repository.TiendaRepository;
import com.finanzas.prod.repository.UsuarioRepository;
import com.finanzas.prod.security.JwtUtil;
import com.finanzas.prod.security.UsuarioPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final TiendaRepository tiendaRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas"));

        if (!Boolean.TRUE.equals(usuario.getEstadoActivo())) {
            throw new BusinessException("El usuario se encuentra inactivo. Contacte al administrador.");
        }

        if (!passwordEncoder.matches(request.password(), usuario.getPasswordHash())) {
            throw new BadCredentialsException("Credenciales inválidas");
        }

        return toAuthResponse(usuario, resolveTiendaInfo(usuario));
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        String username = request.username().trim();
        if (usuarioRepository.existsByEmail(email)) {
            throw new BusinessException("El correo electrónico ya está registrado.");
        }
        if (usuarioRepository.existsByUsername(username)) {
            throw new BusinessException("El nombre de usuario ya está en uso.");
        }

        Usuario nuevo = Usuario.builder()
                .username(username)
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .rol(Rol.CLIENTE)
                .estadoActivo(true)
                .nombres(request.nombres().trim())
                .apellidos(request.apellidos().trim())
                .telefono(request.telefono() != null ? request.telefono().trim() : null)
                .build();

        usuarioRepository.save(nuevo);
        return toAuthResponse(nuevo, new TiendaInfo(null, null));
    }

    public UserProfileDto getCurrentUser(UsuarioPrincipal principal) {
        Usuario usuario = usuarioRepository.findById(principal.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        TiendaInfo tiendaInfo = resolveTiendaInfo(usuario);
        return toProfile(usuario, tiendaInfo);
    }

    private TiendaInfo resolveTiendaInfo(Usuario usuario) {
        if (usuario.getRol() == Rol.ADMIN_TIENDA) {
            return tiendaRepository.findByUsuarioAdminIdUsuario(usuario.getIdUsuario())
                    .map(t -> new TiendaInfo(t.getIdTienda(), t.getNombreComercial()))
                    .orElse(new TiendaInfo(null, null));
        }
        if (usuario.getRol() == Rol.CLIENTE) {
            return usuarioRepository.findClienteTiendaIdByUsuarioId(usuario.getIdUsuario())
                    .flatMap(tiendaRepository::findById)
                    .map(t -> new TiendaInfo(t.getIdTienda(), t.getNombreComercial()))
                    .orElse(new TiendaInfo(null, null));
        }
        return new TiendaInfo(null, "Plataforma Global");
    }

    private AuthResponse toAuthResponse(Usuario u, TiendaInfo ti) {
        String token = jwtUtil.generateToken(
                u.getIdUsuario(),
                u.getEmail(),
                u.getRol(),
                ti.idTienda(),
                u.getNombres(),
                u.getApellidos()
        );
        return new AuthResponse(token, toProfile(u, ti));
    }

    private UserProfileDto toProfile(Usuario u, TiendaInfo ti) {
        return new UserProfileDto(
                u.getIdUsuario(),
                u.getUsername(),
                u.getEmail(),
                u.getRol(),
                ti.idTienda(),
                ti.nombreTienda(),
                u.getNombres(),
                u.getApellidos(),
                u.getTelefono(),
                u.getEstadoActivo()
        );
    }

    private record TiendaInfo(Integer idTienda, String nombreTienda) {}
}
