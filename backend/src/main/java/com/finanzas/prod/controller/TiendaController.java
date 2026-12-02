package com.finanzas.prod.controller;

import com.finanzas.prod.dto.TiendaDtos.*;
import com.finanzas.prod.service.TiendaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tiendas")
@PreAuthorize("hasRole('ADMIN_SISTEMA')")
@RequiredArgsConstructor
public class TiendaController {

    private final TiendaService tiendaService;

    @GetMapping
    public ResponseEntity<List<TiendaResponse>> listar() {
        return ResponseEntity.ok(tiendaService.listarTodas());
    }

    @PostMapping
    public ResponseEntity<TiendaResponse> crear(@Valid @RequestBody TiendaCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tiendaService.crearTienda(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TiendaResponse> actualizar(@PathVariable Integer id,
                                                     @Valid @RequestBody TiendaUpdateRequest request) {
        return ResponseEntity.ok(tiendaService.actualizarTienda(id, request));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<TiendaResponse> cambiarEstado(@PathVariable Integer id,
                                                        @RequestBody(required = false) EstadoRequest request) {
        Boolean estado = request != null ? request.estadoActivo() : null;
        return ResponseEntity.ok(tiendaService.cambiarEstado(id, estado));
    }
}
