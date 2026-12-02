package com.finanzas.prod.controller;

import com.finanzas.prod.dto.ClienteDtos.ClienteResponse;
import com.finanzas.prod.dto.EstadoCuentaDtos.EstadoCuentaResponse;
import com.finanzas.prod.dto.FiadoDtos.*;
import com.finanzas.prod.dto.ProductoDtos.ProductoResponse;
import com.finanzas.prod.security.UsuarioPrincipal;
import com.finanzas.prod.service.MiCuentaService;
import com.finanzas.prod.service.ProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mi-cuenta")
@PreAuthorize("hasRole('CLIENTE')")
@RequiredArgsConstructor
public class MiCuentaController {

    private final MiCuentaService service;
    private final ProductoService productoService;

    @GetMapping
    public List<ClienteResponse> cuentas(@AuthenticationPrincipal UsuarioPrincipal principal) {
        return service.cuentas(principal);
    }

    /** Productos de todas las tiendas. */
    @GetMapping("/catalogo")
    public List<ProductoResponse> catalogo() {
        return productoService.catalogoGeneral();
    }

    @GetMapping("/condiciones/{idTienda}")
    public ClienteResponse condiciones(@PathVariable Integer idTienda, @AuthenticationPrincipal UsuarioPrincipal principal) {
        return service.condiciones(idTienda, principal);
    }

    @PostMapping("/compras/simular")
    public SimulacionResponse simular(@Valid @RequestBody CompraRequest request, @AuthenticationPrincipal UsuarioPrincipal principal) {
        return service.simular(request, principal);
    }

    /** Compra y, si es la primera en esa tienda, afilia al usuario como cliente. */
    @PostMapping("/compras")
    @ResponseStatus(HttpStatus.CREATED)
    public FiadoResponse comprar(@Valid @RequestBody CompraRequest request, @AuthenticationPrincipal UsuarioPrincipal principal) {
        return service.comprar(request, principal);
    }

    /** Compras con su detalle y cronograma. */
    @GetMapping("/compras")
    public List<FiadoResponse> compras(@AuthenticationPrincipal UsuarioPrincipal principal) {
        return service.compras(principal);
    }

    @GetMapping("/estados-cuenta")
    public List<EstadoCuentaResponse> estados(@AuthenticationPrincipal UsuarioPrincipal principal) {
        return service.estados(principal);
    }

    @GetMapping("/estados-cuenta/{id}")
    public EstadoCuentaResponse estado(@PathVariable Integer id, @AuthenticationPrincipal UsuarioPrincipal principal) {
        return service.estado(id, principal);
    }
}
