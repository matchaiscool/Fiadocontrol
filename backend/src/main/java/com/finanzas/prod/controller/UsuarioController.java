package com.finanzas.prod.controller;

import com.finanzas.prod.dto.UsuarioDtos.*;
import com.finanzas.prod.security.UsuarioPrincipal;
import com.finanzas.prod.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@PreAuthorize("hasAnyRole('ADMIN_SISTEMA', 'ADMIN_TIENDA')")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    public ResponseEntity<List<UsuarioResponse>> listar(@AuthenticationPrincipal UsuarioPrincipal principal) {
        return ResponseEntity.ok(usuarioService.listar(principal));
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody UsuarioCreateRequest request,
                                                 @AuthenticationPrincipal UsuarioPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.crear(request, principal));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<UsuarioResponse> cambiarEstado(@PathVariable Integer id,
                                                         @RequestBody(required = false) UsuarioEstadoRequest request,
                                                         @AuthenticationPrincipal UsuarioPrincipal principal) {
        Boolean estado = request != null ? request.estadoActivo() : null;
        return ResponseEntity.ok(usuarioService.cambiarEstado(id, estado, principal));
    }
}
