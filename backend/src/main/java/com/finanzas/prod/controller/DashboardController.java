package com.finanzas.prod.controller;

import com.finanzas.prod.dto.DashboardDtos.DashboardResponse;
import com.finanzas.prod.security.UsuarioPrincipal;
import com.finanzas.prod.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@PreAuthorize("hasRole('ADMIN_TIENDA')")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService service;

    @GetMapping
    public DashboardResponse obtener(@AuthenticationPrincipal UsuarioPrincipal principal) {
        return service.obtener(principal);
    }
}
