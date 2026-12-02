package com.finanzas.prod.controller;

import com.finanzas.prod.dto.FiadoDtos.*;
import com.finanzas.prod.security.UsuarioPrincipal;
import com.finanzas.prod.service.FiadoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fiados")
@PreAuthorize("hasRole('ADMIN_TIENDA')")
@RequiredArgsConstructor
public class FiadoController {

    private final FiadoService fiadoService;

    @GetMapping
    public ResponseEntity<List<FiadoResponse>> listar(@AuthenticationPrincipal UsuarioPrincipal principal) {
        return ResponseEntity.ok(fiadoService.listar(principal));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FiadoResponse> obtener(@PathVariable Integer id,
                                                 @AuthenticationPrincipal UsuarioPrincipal principal) {
        return ResponseEntity.ok(fiadoService.obtenerPorId(id, principal));
    }

    @PostMapping("/simular")
    public ResponseEntity<SimulacionResponse> simular(@Valid @RequestBody FiadoRequest request,
                                                      @AuthenticationPrincipal UsuarioPrincipal principal) {
        return ResponseEntity.ok(fiadoService.simular(request, principal));
    }

    @PostMapping
    public ResponseEntity<FiadoResponse> registrar(@Valid @RequestBody FiadoRequest request,
                                                   @AuthenticationPrincipal UsuarioPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fiadoService.registrar(request, principal));
    }
}
