package com.finanzas.prod.service;

import com.finanzas.prod.dto.TiendaDtos.*;
import com.finanzas.prod.exception.BusinessException;
import com.finanzas.prod.exception.ResourceNotFoundException;
import com.finanzas.prod.model.Rol;
import com.finanzas.prod.model.Tienda;
import com.finanzas.prod.model.Usuario;
import com.finanzas.prod.repository.TiendaRepository;
import com.finanzas.prod.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TiendaService {

    private final TiendaRepository tiendaRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public List<TiendaResponse> listarTodas() {
        return tiendaRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public TiendaResponse crearTienda(TiendaCreateRequest req) {
        if (tiendaRepository.existsByRucComerciante(req.rucComerciante().trim())) {
            throw new BusinessException("Ya existe un comercio registrado con el RUC " + req.rucComerciante());
        }
        String email = req.adminEmail().trim().toLowerCase();
        String username = req.adminUsername().trim();
        if (usuarioRepository.existsByEmail(email)) {
            throw new BusinessException("El correo del administrador ya está registrado.");
        }
        if (usuarioRepository.existsByUsername(username)) {
            throw new BusinessException("El nombre de usuario del administrador ya está en uso.");
        }

        Usuario admin = Usuario.builder()
                .username(username)
                .email(email)
                .passwordHash(passwordEncoder.encode(req.adminPassword()))
                .rol(Rol.ADMIN_TIENDA)
                .estadoActivo(true)
                .nombres(req.adminNombres().trim())
                .apellidos(req.adminApellidos().trim())
                .telefono(req.telefono().trim())
                .build();
        admin = usuarioRepository.save(admin);

        Tienda tienda = Tienda.builder()
                .usuarioAdmin(admin)
                .nombreComercial(req.nombreComercial().trim())
                .giroNegocio(req.giroNegocio().trim())
                .rucComerciante(req.rucComerciante().trim())
                .dniComerciante(req.dniComerciante().trim())
                .direccion(req.direccion().trim())
                .telefono(req.telefono().trim())
                .estadoActivo(true)
                .build();
        tienda = tiendaRepository.save(tienda);

        return toResponse(tienda);
    }

    @Transactional
    public TiendaResponse actualizarTienda(Integer id, TiendaUpdateRequest req) {
        Tienda tienda = tiendaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comercio no encontrado"));
        tienda.setNombreComercial(req.nombreComercial().trim());
        tienda.setGiroNegocio(req.giroNegocio().trim());
        tienda.setDireccion(req.direccion().trim());
        tienda.setTelefono(req.telefono().trim());
        return toResponse(tiendaRepository.save(tienda));
    }

    @Transactional
    public TiendaResponse cambiarEstado(Integer id, Boolean estadoActivo) {
        Tienda tienda = tiendaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comercio no encontrado"));
        boolean nuevoEstado = estadoActivo != null ? estadoActivo : !Boolean.TRUE.equals(tienda.getEstadoActivo());
        tienda.setEstadoActivo(nuevoEstado);
        tienda.getUsuarioAdmin().setEstadoActivo(nuevoEstado);
        usuarioRepository.save(tienda.getUsuarioAdmin());
        return toResponse(tiendaRepository.save(tienda));
    }

    private TiendaResponse toResponse(Tienda t) {
        Usuario admin = t.getUsuarioAdmin();
        String nombreCompleto = ((admin.getNombres() != null ? admin.getNombres() : "") + " " +
                (admin.getApellidos() != null ? admin.getApellidos() : "")).trim();
        return new TiendaResponse(
                t.getIdTienda(),
                t.getNombreComercial(),
                t.getGiroNegocio(),
                t.getRucComerciante(),
                t.getDniComerciante(),
                t.getDireccion(),
                t.getTelefono(),
                t.getEstadoActivo(),
                admin.getIdUsuario(),
                nombreCompleto.isEmpty() ? admin.getUsername() : nombreCompleto,
                admin.getEmail()
        );
    }
}
