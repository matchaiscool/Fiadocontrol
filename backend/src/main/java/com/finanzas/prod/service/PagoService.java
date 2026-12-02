package com.finanzas.prod.service;

import com.finanzas.prod.dto.EstadoCuentaDtos.EvaluacionResponse;
import com.finanzas.prod.dto.PagoDtos.*;
import com.finanzas.prod.exception.BusinessException;
import com.finanzas.prod.exception.ResourceNotFoundException;
import com.finanzas.prod.model.*;
import com.finanzas.prod.repository.*;
import com.finanzas.prod.security.UsuarioPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.util.*;

@Service
@RequiredArgsConstructor
public class PagoService {

    private final PagoRepository pagoRepository;
    private final EstadoCuentaRepository estadoRepository;
    private final EstadoCuentaService estadoCuentaService;
    private final ClienteRepository clienteRepository;
    private final FiadoRepository fiadoRepository;
    private final CronogramaPagoRepository cuotaRepository;

    @Transactional(readOnly = true)
    public List<PagoResponse> listar(UsuarioPrincipal principal) {
        return pagoRepository.findByEstadoCuentaTiendaIdTiendaOrderByIdPagoDesc(requireTienda(principal))
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public PagoResponse registrar(PagoRequest req, UsuarioPrincipal principal) {
        Integer idTienda = requireTienda(principal);
        Integer idCliente = estadoRepository.buscarIdCliente(req.idEstadoCuenta(), idTienda)
                .orElseThrow(() -> new ResourceNotFoundException("Estado de cuenta no encontrado"));
        // El bloqueo del cliente evita pagos dobles y cambios simultáneos de su saldo
        Cliente cliente = clienteRepository.bloquearPorIdYTienda(idCliente, idTienda)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));
        EstadoCuenta estado = estadoRepository.findByIdEstadoCuentaAndTiendaIdTienda(req.idEstadoCuenta(), idTienda)
                .orElseThrow(() -> new ResourceNotFoundException("Estado de cuenta no encontrado"));
        if ("PAGADO".equals(estado.getEstado())) {
            throw new BusinessException("El estado de cuenta ya fue pagado.");
        }

        LocalDate fecha = req.fechaEvaluacion() != null ? req.fechaEvaluacion() : LocalDate.now();
        EvaluacionResponse ev = estadoCuentaService.calcular(estado, fecha);
        if (req.monto().compareTo(ev.totalExigible()) != 0) {
            throw new BusinessException("No se permiten pagos parciales ni excedentes. El total exigible es "
                    + ev.moneda() + " " + ev.totalExigible() + ".");
        }

        // Prelación estricta: 1.° mora, 2.° interés compensatorio, 3.° capital
        BigDecimal restante = req.monto();
        BigDecimal mora = restante.min(ev.interesMoratorio());
        restante = restante.subtract(mora);
        BigDecimal interes = restante.min(ev.interesCompensatorio());
        BigDecimal capital = restante.subtract(interes);

        BigDecimal liberado = BigDecimal.ZERO;
        for (Fiado f : fiadoRepository.findByEstadoCuentaIdEstadoCuentaOrderByFechaHoraCompraAsc(estado.getIdEstadoCuenta())) {
            f.setEstado("PAGADO");
            liberado = liberado.add(f.getMontoPrincipal());
        }
        for (CronogramaPago q : cuotaRepository.findByEstadoCuentaIdEstadoCuentaOrderByFiadoFechaHoraCompraAsc(estado.getIdEstadoCuenta())) {
            q.setEstado("PAGADO");
            liberado = liberado.add(principalDeCuota(q));
            Fiado f = q.getFiado();
            if (f.getCronograma().stream().allMatch(x -> "PAGADO".equals(x.getEstado()))) {
                f.setEstado("PAGADO");
            }
        }
        cliente.setSaldoUtilizado(cliente.getSaldoUtilizado().subtract(liberado).max(BigDecimal.ZERO));

        estado.setTotalInteresMoratorio(mora);
        estado.setMontoTotalExigible(ev.totalExigible());
        estado.setEstado("PAGADO");

        return toResponse(pagoRepository.save(Pago.builder()
                .estadoCuenta(estado)
                .fechaPago(LocalDateTime.of(fecha, LocalTime.now()))
                .diasMora(ev.diasMora())
                .montoMoraPagado(mora)
                .montoInteresPagado(interes)
                .montoCapitalPagado(capital)
                .montoTotalPagado(req.monto())
                .metodoPago(req.metodoPago())
                .build()));
    }

    /**
     * La línea de crédito se consumió por P_0, pero las amortizaciones suman P_cap (incluye la gracia).
     * Cada cuota libera su parte proporcional de P_0; se usa el acumulado para que la suma sea P_0 exacto.
     */
    BigDecimal principalDeCuota(CronogramaPago q) {
        return principalAcumulado(q.getFiado(), q.getSaldoFinal())
                .subtract(principalAcumulado(q.getFiado(), q.getSaldoInicial()));
    }

    private BigDecimal principalAcumulado(Fiado f, BigDecimal saldo) {
        return f.getMontoPrincipal().multiply(f.getMontoCapitalizado().subtract(saldo))
                .divide(f.getMontoCapitalizado(), 2, RoundingMode.HALF_UP);
    }

    private Integer requireTienda(UsuarioPrincipal principal) {
        if (principal.getIdTienda() == null) {
            throw new BusinessException("El usuario no está asociado a un comercio.");
        }
        return principal.getIdTienda();
    }

    public PagoResponse toResponse(Pago p) {
        Cliente c = p.getEstadoCuenta().getCliente();
        return new PagoResponse(p.getIdPago(), p.getEstadoCuenta().getIdEstadoCuenta(),
                c.getNombres() + " " + c.getApellidos(), c.getMoneda(), p.getFechaPago(), p.getDiasMora(),
                p.getMontoMoraPagado(), p.getMontoInteresPagado(), p.getMontoCapitalPagado(),
                p.getMontoTotalPagado(), p.getMetodoPago());
    }
}
