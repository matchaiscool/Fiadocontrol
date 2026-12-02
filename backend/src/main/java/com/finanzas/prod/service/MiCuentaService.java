package com.finanzas.prod.service;

import com.finanzas.prod.dto.ClienteDtos.ClienteResponse;
import com.finanzas.prod.dto.EstadoCuentaDtos.EstadoCuentaResponse;
import com.finanzas.prod.dto.FiadoDtos.FiadoResponse;
import com.finanzas.prod.exception.ResourceNotFoundException;
import com.finanzas.prod.model.Cliente;
import com.finanzas.prod.repository.*;
import com.finanzas.prod.security.UsuarioPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Consultas del cliente. Siempre parten del usuario autenticado, nunca de un id enviado. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MiCuentaService {

    private final ClienteRepository clienteRepository;
    private final FiadoRepository fiadoRepository;
    private final EstadoCuentaRepository estadoRepository;
    private final ClienteService clienteService;
    private final FiadoService fiadoService;
    private final EstadoCuentaService estadoCuentaService;

    public ClienteResponse resumen(UsuarioPrincipal principal) {
        return clienteService.toResponse(cliente(principal));
    }

    public List<FiadoResponse> compras(UsuarioPrincipal principal) {
        return fiadoRepository.findByClienteIdClienteOrderByFechaHoraCompraDesc(cliente(principal).getIdCliente())
                .stream().map(fiadoService::toResponse).toList();
    }

    public List<EstadoCuentaResponse> estados(UsuarioPrincipal principal) {
        return estadoRepository.findByClienteIdClienteOrderByFechaCorteDesc(cliente(principal).getIdCliente())
                .stream().map(e -> estadoCuentaService.toResponse(e, List.of())).toList();
    }

    public EstadoCuentaResponse estado(Integer id, UsuarioPrincipal principal) {
        return estadoRepository.findByIdEstadoCuentaAndClienteIdCliente(id, cliente(principal).getIdCliente())
                .map(estadoCuentaService::detallar)
                .orElseThrow(() -> new ResourceNotFoundException("Estado de cuenta no encontrado"));
    }

    private Cliente cliente(UsuarioPrincipal principal) {
        return clienteRepository.findByUsuarioIdUsuario(principal.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Su usuario aún no está vinculado a un cliente. Consulte con su comercio."));
    }
}
