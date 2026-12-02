package com.finanzas.prod.service;

import com.finanzas.prod.dto.ClienteDtos.*;
import com.finanzas.prod.exception.BusinessException;
import com.finanzas.prod.exception.ResourceNotFoundException;
import com.finanzas.prod.model.Cliente;
import com.finanzas.prod.model.Rol;
import com.finanzas.prod.model.Tienda;
import com.finanzas.prod.model.Usuario;
import com.finanzas.prod.repository.ClienteRepository;
import com.finanzas.prod.repository.TiendaRepository;
import com.finanzas.prod.repository.UsuarioRepository;
import com.finanzas.prod.security.UsuarioPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final TiendaRepository tiendaRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public List<ClienteResponse> listar(UsuarioPrincipal principal, String q) {
        Integer idTienda = requireTienda(principal);
        List<Cliente> lista = clienteRepository.findByTiendaIdTiendaOrderByIdClienteDesc(idTienda);
        if (q != null && !q.isBlank()) {
            String term = q.trim().toLowerCase();
            lista = lista.stream()
                    .filter(c -> c.getDni().contains(term)
                            || (c.getNombres() + " " + c.getApellidos()).toLowerCase().contains(term)
                            || c.getTelefono().contains(term))
                    .toList();
        }
        return lista.stream().map(this::toResponse).toList();
    }

    public ClienteResponse obtenerPorId(Integer id, UsuarioPrincipal principal) {
        Integer idTienda = requireTienda(principal);
        Cliente c = clienteRepository.findByIdClienteAndTiendaIdTienda(id, idTienda)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));
        return toResponse(c);
    }

    @Transactional
    public ClienteResponse crear(ClienteRequest req, UsuarioPrincipal principal) {
        Integer idTienda = requireTienda(principal);
        validarFechasCiclo(req.diaCorte(), req.diaPago());

        if (clienteRepository.existsByTiendaIdTiendaAndDni(idTienda, req.dni().trim())) {
            throw new BusinessException("Ya existe un cliente registrado con el DNI " + req.dni() + " en este comercio.");
        }

        Tienda tienda = tiendaRepository.findById(idTienda)
                .orElseThrow(() -> new ResourceNotFoundException("Comercio no encontrado"));

        String email = (req.email() != null && !req.email().isBlank())
                ? req.email().trim().toLowerCase()
                : "cliente_" + req.dni().trim() + "_" + idTienda + "@fiadocontrol.com";

        if (usuarioRepository.existsByEmail(email)) {
            throw new BusinessException("El correo electrónico ya está registrado en el sistema.");
        }

        String rawPassword = (req.password() != null && !req.password().isBlank()) ? req.password() : req.dni().trim();
        String username = "cli_" + req.dni().trim() + "_" + idTienda;
        if (usuarioRepository.existsByUsername(username)) {
            username = username + "_" + System.currentTimeMillis() % 1000;
        }

        Usuario usuario = Usuario.builder()
                .username(username)
                .email(email)
                .passwordHash(passwordEncoder.encode(rawPassword))
                .rol(Rol.CLIENTE)
                .estadoActivo(true)
                .nombres(req.nombres().trim())
                .apellidos(req.apellidos().trim())
                .telefono(req.telefono().trim())
                .build();
        usuario = usuarioRepository.save(usuario);

        Cliente cliente = Cliente.builder()
                .usuario(usuario)
                .tienda(tienda)
                .nombres(req.nombres().trim())
                .apellidos(req.apellidos().trim())
                .dni(req.dni().trim())
                .direccion(req.direccion().trim())
                .telefono(req.telefono().trim())
                .moneda(req.moneda() != null ? req.moneda() : "PEN")
                .limiteCredito(req.limiteCredito())
                .saldoUtilizado(BigDecimal.ZERO)
                .maxMeses(req.maxMeses())
                .tipoTasa(req.tipoTasa())
                .periodoTasa(req.periodoTasa())
                .capitalizacionDias(req.capitalizacionDias())
                .tasaCompensatoria(req.tasaCompensatoria())
                .tasaMoratoria(req.tasaMoratoria())
                .tipoTasaMora(req.tipoTasaMora() != null ? req.tipoTasaMora() : "NOMINAL")
                .periodoTasaMora(req.periodoTasaMora() != null ? req.periodoTasaMora() : "ANUAL")
                .capitalizacionDiasMora(req.capitalizacionDiasMora() != null ? req.capitalizacionDiasMora() : 1)
                .diaCorte(req.diaCorte())
                .diaPago(req.diaPago())
                .estadoActivo(req.estadoActivo() != null ? req.estadoActivo() : true)
                .build();

        return toResponse(clienteRepository.save(cliente));
    }

    @Transactional
    public ClienteResponse actualizar(Integer id, ClienteRequest req, UsuarioPrincipal principal) {
        Integer idTienda = requireTienda(principal);
        validarFechasCiclo(req.diaCorte(), req.diaPago());

        Cliente c = clienteRepository.findByIdClienteAndTiendaIdTienda(id, idTienda)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));

        if (!c.getDni().equals(req.dni().trim())
                && clienteRepository.existsByTiendaIdTiendaAndDni(idTienda, req.dni().trim())) {
            throw new BusinessException("Ya existe otro cliente con el DNI " + req.dni());
        }

        c.setNombres(req.nombres().trim());
        c.setApellidos(req.apellidos().trim());
        c.setDni(req.dni().trim());
        c.setDireccion(req.direccion().trim());
        c.setTelefono(req.telefono().trim());
        if (req.moneda() != null) c.setMoneda(req.moneda());
        c.setLimiteCredito(req.limiteCredito());
        c.setMaxMeses(req.maxMeses());
        c.setTipoTasa(req.tipoTasa());
        c.setPeriodoTasa(req.periodoTasa());
        c.setCapitalizacionDias(req.capitalizacionDias());
        c.setTasaCompensatoria(req.tasaCompensatoria());
        c.setTasaMoratoria(req.tasaMoratoria());
        if (req.tipoTasaMora() != null) c.setTipoTasaMora(req.tipoTasaMora());
        if (req.periodoTasaMora() != null) c.setPeriodoTasaMora(req.periodoTasaMora());
        if (req.capitalizacionDiasMora() != null) c.setCapitalizacionDiasMora(req.capitalizacionDiasMora());
        c.setDiaCorte(req.diaCorte());
        c.setDiaPago(req.diaPago());
        if (req.estadoActivo() != null) c.setEstadoActivo(req.estadoActivo());

        return toResponse(clienteRepository.save(c));
    }

    @Transactional
    public ClienteResponse cambiarEstado(Integer id, UsuarioPrincipal principal) {
        Integer idTienda = requireTienda(principal);
        Cliente c = clienteRepository.findByIdClienteAndTiendaIdTienda(id, idTienda)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));
        c.setEstadoActivo(!Boolean.TRUE.equals(c.getEstadoActivo()));
        return toResponse(clienteRepository.save(c));
    }

    private void validarFechasCiclo(Integer diaCorte, Integer diaPago) {
        if (diaPago <= diaCorte) {
            throw new BusinessException("El día de pago (" + diaPago + ") debe ser posterior al día de corte (" + diaCorte + ") dentro del ciclo.");
        }
    }

    private Integer requireTienda(UsuarioPrincipal principal) {
        if (principal.getIdTienda() == null) {
            throw new BusinessException("El usuario no está asociado a un comercio.");
        }
        return principal.getIdTienda();
    }

    public ClienteResponse toResponse(Cliente c) {
        BigDecimal disponible = c.getLimiteCredito().subtract(c.getSaldoUtilizado());
        return new ClienteResponse(
                c.getIdCliente(),
                c.getUsuario().getIdUsuario(),
                c.getTienda().getIdTienda(),
                c.getNombres(),
                c.getApellidos(),
                c.getDni(),
                c.getDireccion(),
                c.getTelefono(),
                c.getUsuario().getEmail(),
                c.getMoneda(),
                c.getLimiteCredito(),
                c.getSaldoUtilizado(),
                disponible,
                c.getMaxMeses(),
                c.getTipoTasa(),
                c.getPeriodoTasa(),
                c.getCapitalizacionDias(),
                c.getTasaCompensatoria(),
                c.getTasaMoratoria(),
                c.getTipoTasaMora(),
                c.getPeriodoTasaMora(),
                c.getCapitalizacionDiasMora(),
                c.getDiaCorte(),
                c.getDiaPago(),
                c.getEstadoActivo()
        );
    }
}
