package com.finanzas.prod.service;

import com.finanzas.prod.dto.UsuarioDtos.*;
import com.finanzas.prod.exception.BusinessException;
import com.finanzas.prod.exception.ResourceNotFoundException;
import com.finanzas.prod.model.Rol;
import com.finanzas.prod.model.Usuario;
import com.finanzas.prod.repository.UsuarioRepository;
import com.finanzas.prod.security.UsuarioPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public List<UsuarioResponse> listar(UsuarioPrincipal principal) {
        return visibles(principal).stream().map(this::toResponse).toList();
    }

    /** El admin de tienda solo alcanza a los clientes de su tienda y a sí mismo. */
    private List<Usuario> visibles(UsuarioPrincipal principal) {
        return principal.getRol() == Rol.ADMIN_SISTEMA
                ? usuarioRepository.findAll()
                : usuarioRepository.findVisibles(principal.getIdUsuario(), principal.getIdTienda());
    }

    @Transactional
    public UsuarioResponse crear(UsuarioCreateRequest req, UsuarioPrincipal principal) {
        if (principal.getRol() == Rol.ADMIN_TIENDA && req.rol() == Rol.ADMIN_SISTEMA) {
            throw new BusinessException("No tiene permisos para crear usuarios ADMIN_SISTEMA.");
        }
        String email = req.email().trim().toLowerCase();
        String username = (req.username() != null && !req.username().isBlank())
                ? req.username().trim()
                : email.substring(0, email.indexOf('@'));

        if (usuarioRepository.existsByEmail(email)) {
            throw new BusinessException("El correo electrónico ya está registrado.");
        }
        if (usuarioRepository.existsByUsername(username)) {
            username = username + "_" + System.currentTimeMillis() % 10000;
        }

        Usuario u = Usuario.builder()
                .username(username)
                .email(email)
                .passwordHash(passwordEncoder.encode(req.password()))
                .rol(req.rol())
                .nombres(req.nombres().trim())
                .apellidos(req.apellidos().trim())
                .telefono(req.telefono() != null ? req.telefono().trim() : null)
                .estadoActivo(req.estadoActivo() != null ? req.estadoActivo() : true)
                .build();

        return toResponse(usuarioRepository.save(u));
    }

    @Transactional
    public UsuarioResponse cambiarEstado(Integer id, Boolean estadoActivo, UsuarioPrincipal principal) {
        Usuario u = visibles(principal).stream().filter(x -> x.getIdUsuario().equals(id)).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        boolean nuevoEstado = estadoActivo != null ? estadoActivo : !Boolean.TRUE.equals(u.getEstadoActivo());
        u.setEstadoActivo(nuevoEstado);
        return toResponse(usuarioRepository.save(u));
    }

    private UsuarioResponse toResponse(Usuario u) {
        return new UsuarioResponse(
                u.getIdUsuario(),
                u.getUsername(),
                u.getEmail(),
                u.getRol(),
                u.getNombres(),
                u.getApellidos(),
                u.getTelefono(),
                u.getEstadoActivo(),
                u.getFechaCreacion()
        );
    }
}
