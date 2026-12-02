package com.finanzas.prod.service;

import com.finanzas.prod.dto.DashboardDtos.*;
import com.finanzas.prod.exception.BusinessException;
import com.finanzas.prod.model.Cliente;
import com.finanzas.prod.repository.*;
import com.finanzas.prod.security.UsuarioPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ClienteRepository clienteRepository;
    private final FiadoRepository fiadoRepository;
    private final CronogramaPagoRepository cuotaRepository;
    private final PagoRepository pagoRepository;

    @Transactional(readOnly = true)
    public DashboardResponse obtener(UsuarioPrincipal principal) {
        Integer idTienda = principal.getIdTienda();
        if (idTienda == null) {
            throw new BusinessException("El usuario no está asociado a un comercio.");
        }
        LocalDate hoy = LocalDate.now();
        // Clientes distintos con alguna deuda vencida, aunque aún no se haya generado su estado de cuenta
        Set<Integer> vencidos = new HashSet<>(fiadoRepository.clientesConFinMesVencido(idTienda, hoy));
        vencidos.addAll(cuotaRepository.clientesConCuotaVencida(idTienda, hoy));

        List<MovimientoResponse> movimientos = new ArrayList<>();
        fiadoRepository.findTop5ByTiendaIdTiendaOrderByFechaHoraCompraDescIdFiadoDesc(idTienda).forEach(f ->
                movimientos.add(new MovimientoResponse(f.getFechaHoraCompra(), "COMPRA", nombre(f.getCliente()),
                        f.getCliente().getMoneda(), f.getMontoPrincipal())));
        pagoRepository.findTop5ByEstadoCuentaTiendaIdTiendaOrderByFechaPagoDescIdPagoDesc(idTienda).forEach(p ->
                movimientos.add(new MovimientoResponse(p.getFechaPago(), "PAGO", nombre(p.getEstadoCuenta().getCliente()),
                        p.getEstadoCuenta().getCliente().getMoneda(), p.getMontoTotalPagado())));
        movimientos.sort(Comparator.comparing(MovimientoResponse::fecha).reversed());

        return new DashboardResponse(
                clienteRepository.countByTiendaIdTienda(idTienda),
                fiadoRepository.countByTiendaIdTiendaAndEstado(idTienda, "ACTIVO"),
                vencidos.size(),
                movimientos.stream().limit(5).toList());
    }

    private String nombre(Cliente c) {
        return c.getNombres() + " " + c.getApellidos();
    }
}
