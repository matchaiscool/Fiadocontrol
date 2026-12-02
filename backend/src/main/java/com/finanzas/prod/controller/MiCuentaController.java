package com.finanzas.prod.controller;

import com.finanzas.prod.dto.ClienteDtos.ClienteResponse;
import com.finanzas.prod.dto.EstadoCuentaDtos.EstadoCuentaResponse;
import com.finanzas.prod.dto.FiadoDtos.FiadoResponse;
import com.finanzas.prod.security.UsuarioPrincipal;
import com.finanzas.prod.service.MiCuentaService;
import lombok.RequiredArgsConstructor;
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

    @GetMapping
    public ClienteResponse resumen(@AuthenticationPrincipal UsuarioPrincipal principal) {
        return service.resumen(principal);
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
