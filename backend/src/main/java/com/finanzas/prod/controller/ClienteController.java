package com.finanzas.prod.controller;

import com.finanzas.prod.dto.ClienteDtos.*;
import com.finanzas.prod.security.UsuarioPrincipal;
import com.finanzas.prod.service.ClienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
@PreAuthorize("hasRole('ADMIN_TIENDA')")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService clienteService;

    @GetMapping
    public ResponseEntity<List<ClienteResponse>> listar(
            @AuthenticationPrincipal UsuarioPrincipal principal,
            @RequestParam(required = false) String q) {
        return ResponseEntity.ok(clienteService.listar(principal, q));
    }

    @GetMapping("/usuarios-disponibles")
    public List<UsuarioDisponible> usuariosDisponibles(@AuthenticationPrincipal UsuarioPrincipal principal) {
        return clienteService.usuariosDisponibles(principal);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponse> obtener(
            @PathVariable Integer id,
            @AuthenticationPrincipal UsuarioPrincipal principal) {
        return ResponseEntity.ok(clienteService.obtenerPorId(id, principal));
    }

    @PostMapping
    public ResponseEntity<ClienteResponse> crear(
            @Valid @RequestBody ClienteRequest request,
            @AuthenticationPrincipal UsuarioPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.crear(request, principal));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponse> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody ClienteRequest request,
            @AuthenticationPrincipal UsuarioPrincipal principal) {
        return ResponseEntity.ok(clienteService.actualizar(id, request, principal));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<ClienteResponse> cambiarEstado(
            @PathVariable Integer id,
            @AuthenticationPrincipal UsuarioPrincipal principal) {
        return ResponseEntity.ok(clienteService.cambiarEstado(id, principal));
    }
}
