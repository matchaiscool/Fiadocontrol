package com.finanzas.prod.controller;

import com.finanzas.prod.dto.EstadoCuentaDtos.*;
import com.finanzas.prod.service.EstadoCuentaService;
import com.finanzas.prod.security.UsuarioPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/estados-cuenta")
@PreAuthorize("hasRole('ADMIN_TIENDA')")
@RequiredArgsConstructor
public class EstadoCuentaController {

    private final EstadoCuentaService service;

    @GetMapping
    public List<EstadoCuentaResponse> listar(@RequestParam(required = false) Integer idCliente,
                                             @AuthenticationPrincipal UsuarioPrincipal principal) {
        return service.listar(idCliente, principal);
    }

    @GetMapping("/{id}")
    public EstadoCuentaResponse obtener(@PathVariable Integer id, @AuthenticationPrincipal UsuarioPrincipal principal) {
        return service.obtener(id, principal);
    }

    @PostMapping("/generar")
    public ResponseEntity<EstadoCuentaResponse> generar(@Valid @RequestBody GenerarRequest request,
                                                       @AuthenticationPrincipal UsuarioPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.generar(request, principal));
    }

    @GetMapping("/{id}/evaluar")
    public EvaluacionResponse evaluar(@PathVariable Integer id,
                                      @RequestParam(required = false) LocalDate fechaEvaluacion,
                                      @AuthenticationPrincipal UsuarioPrincipal principal) {
        return service.evaluar(id, fechaEvaluacion, principal);
    }
}
