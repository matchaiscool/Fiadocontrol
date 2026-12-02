package com.finanzas.prod.service;

import com.finanzas.prod.dto.ClienteDtos.ClienteResponse;
import com.finanzas.prod.dto.EstadoCuentaDtos.EstadoCuentaResponse;
import com.finanzas.prod.dto.FiadoDtos.*;
import com.finanzas.prod.exception.BusinessException;
import com.finanzas.prod.exception.ResourceNotFoundException;
import com.finanzas.prod.model.Cliente;
import com.finanzas.prod.model.Tienda;
import com.finanzas.prod.model.Usuario;
import com.finanzas.prod.repository.*;
import com.finanzas.prod.security.UsuarioPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

/** Consultas y compras del cliente. Siempre parten del usuario autenticado, nunca de un id enviado. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MiCuentaService {

    private final ClienteRepository clienteRepository;
    private final TiendaRepository tiendaRepository;
    private final UsuarioRepository usuarioRepository;
    private final FiadoRepository fiadoRepository;
    private final EstadoCuentaRepository estadoRepository;
    private final ClienteService clienteService;
    private final FiadoService fiadoService;
    private final EstadoCuentaService estadoCuentaService;

    /** Una cuenta por cada tienda a la que está afiliado. */
    public List<ClienteResponse> cuentas(UsuarioPrincipal principal) {
        return clienteRepository.findByUsuarioIdUsuarioOrderByIdClienteAsc(principal.getIdUsuario())
                .stream().map(clienteService::toResponse).toList();
    }

    public List<FiadoResponse> compras(UsuarioPrincipal principal) {
        return fiadoRepository.findByClienteUsuarioIdUsuarioOrderByFechaHoraCompraDesc(principal.getIdUsuario())
                .stream().map(fiadoService::toResponse).toList();
    }

    public List<EstadoCuentaResponse> estados(UsuarioPrincipal principal) {
        return estadoRepository.findByClienteUsuarioIdUsuarioOrderByFechaCorteDesc(principal.getIdUsuario())
                .stream().map(e -> estadoCuentaService.toResponse(e, List.of())).toList();
    }

    public EstadoCuentaResponse estado(Integer id, UsuarioPrincipal principal) {
        return estadoRepository.findByIdEstadoCuentaAndClienteUsuarioIdUsuario(id, principal.getIdUsuario())
                .map(estadoCuentaService::detallar)
                .orElseThrow(() -> new ResourceNotFoundException("Estado de cuenta no encontrado"));
    }

    /** Condiciones en la tienda: las pactadas, o las iniciales (idCliente null) si aún no está afiliado. */
    public ClienteResponse condiciones(Integer idTienda, UsuarioPrincipal principal) {
        return clienteService.toResponse(cliente(idTienda, principal));
    }

    public SimulacionResponse simular(CompraRequest req, UsuarioPrincipal principal) {
        Cliente cliente = cliente(req.idTienda(), principal);
        return fiadoService.simular(fiado(req, cliente), cliente, req.idTienda());
    }

    @Transactional
    public FiadoResponse comprar(CompraRequest req, UsuarioPrincipal principal) {
        Cliente cliente = cliente(req.idTienda(), principal);
        if (cliente.getIdCliente() == null) {
            afiliar(cliente, req);
        }
        return fiadoService.registrar(fiado(req, cliente), req.idTienda());
    }

    private Cliente cliente(Integer idTienda, UsuarioPrincipal principal) {
        Tienda tienda = tiendaRepository.findById(idTienda)
                .filter(t -> Boolean.TRUE.equals(t.getEstadoActivo()))
                .orElseThrow(() -> new ResourceNotFoundException("Comercio no encontrado"));
        return clienteRepository.findByUsuarioIdUsuarioAndTiendaIdTienda(principal.getIdUsuario(), idTienda)
                .orElseGet(() -> nuevoCliente(tienda, principal));
    }

    /** Condiciones iniciales de quien se afilia comprando. La tienda puede cambiarlas después. */
    private Cliente nuevoCliente(Tienda tienda, UsuarioPrincipal principal) {
        Usuario usuario = usuarioRepository.findById(principal.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        Cliente nuevo = Cliente.builder()
                .usuario(usuario).tienda(tienda)
                .nombres(usuario.getNombres()).apellidos(usuario.getApellidos()).telefono(usuario.getTelefono())
                .limiteCredito(new BigDecimal("1000.00"))
                .tipoTasa("NOMINAL").periodoTasa("ANUAL")
                .tasaCompensatoria(new BigDecimal("0.24")).tasaMoratoria(new BigDecimal("0.12"))
                .diaCorte(20).diaPago(26)
                .build();
        // Si ya es cliente de otra tienda se usan los mismos datos personales
        clienteRepository.findByUsuarioIdUsuarioOrderByIdClienteAsc(usuario.getIdUsuario()).stream().findFirst().ifPresent(otra -> {
            nuevo.setDni(otra.getDni());
            nuevo.setDireccion(otra.getDireccion());
            nuevo.setTelefono(otra.getTelefono());
        });
        return nuevo;
    }

    private void afiliar(Cliente c, CompraRequest req) {
        if (c.getDni() == null) c.setDni(req.dni());
        if (c.getDireccion() == null) c.setDireccion(req.direccion());
        if (esVacio(c.getTelefono())) c.setTelefono(req.telefono());
        if (esVacio(c.getDni()) || esVacio(c.getDireccion()) || esVacio(c.getTelefono())) {
            throw new BusinessException("Complete su DNI, dirección y teléfono para comprar por primera vez.");
        }
        if (clienteRepository.existsByTiendaIdTiendaAndDni(c.getTienda().getIdTienda(), c.getDni())) {
            throw new BusinessException("Ese DNI ya está registrado en esta tienda con otro usuario. Consulte con la tienda.");
        }
        clienteRepository.save(c);
    }

    private boolean esVacio(String s) {
        return s == null || s.isBlank();
    }

    private FiadoRequest fiado(CompraRequest req, Cliente cliente) {
        if ("USD".equals(cliente.getMoneda())) {
            throw new BusinessException("Su cuenta en esta tienda es en dólares. Compre en la tienda para usar el tipo de cambio del día.");
        }
        return new FiadoRequest(cliente.getIdCliente(), req.modalidadPago(), req.plazoMeses(), null, req.items(),
                LocalDate.now(ZoneId.of("America/Lima")), null);
    }
}
