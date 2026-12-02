package com.finanzas.prod.service;

import com.finanzas.prod.dto.FiadoDtos.*;
import com.finanzas.prod.exception.BusinessException;
import com.finanzas.prod.exception.ResourceNotFoundException;
import com.finanzas.prod.model.*;
import com.finanzas.prod.repository.ClienteRepository;
import com.finanzas.prod.repository.EstadoCuentaRepository;
import com.finanzas.prod.repository.FiadoRepository;
import com.finanzas.prod.repository.ProductoServicioRepository;
import com.finanzas.prod.security.UsuarioPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FiadoService {

    private final FiadoRepository fiadoRepository;
    private final ClienteRepository clienteRepository;
    private final ProductoServicioRepository productoRepository;
    private final EstadoCuentaRepository estadoCuentaRepository;
    private final MotorFinancieroService motor;

    public List<FiadoResponse> listar(UsuarioPrincipal principal) {
        Integer idTienda = principal.requireTienda();
        return fiadoRepository.findByTiendaIdTiendaOrderByIdFiadoDesc(idTienda)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public FiadoResponse obtenerPorId(Integer id, UsuarioPrincipal principal) {
        Integer idTienda = principal.requireTienda();
        Fiado fiado = fiadoRepository.findByIdFiadoAndTiendaIdTienda(id, idTienda)
                .orElseThrow(() -> new ResourceNotFoundException("Crédito / fiado no encontrado"));
        return toResponse(fiado);
    }

    public SimulacionResponse simular(FiadoRequest req, UsuarioPrincipal principal) {
        Integer idTienda = principal.requireTienda();
        Cliente cliente = clienteRepository.findByIdClienteAndTiendaIdTienda(req.idCliente(), idTienda)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));
        return simular(req, cliente, idTienda);
    }

    public SimulacionResponse simular(FiadoRequest req, Cliente cliente, Integer idTienda) {
        BigDecimal montoPrincipal = calcularMontoPrincipal(req, cliente, idTienda, false).montoTotal();
        LocalDate fechaCompra = fechaCompra(req);
        int plazo = plazo(req);

        BigDecimal disponible = cliente.getCreditoDisponible();
        boolean excedeLimite = montoPrincipal.compareTo(disponible) > 0;

        BigDecimal ted = ted(cliente);
        BigDecimal tem = motor.calcularTEM(ted);

        if ("FIN_MES".equalsIgnoreCase(req.modalidadPago())) {
            var sim = motor.simularFinMes(montoPrincipal, ted, fechaCompra, cliente.getDiaCorte(), cliente.getDiaPago());
            return new SimulacionResponse(
                    cliente.getIdCliente(),
                    cliente.getNombreCompleto(),
                    cliente.getMoneda(),
                    cliente.getLimiteCredito(),
                    cliente.getSaldoUtilizado(),
                    disponible,
                    excedeLimite,
                    "FIN_MES",
                    1,
                    fechaCompra,
                    sim.fechaPagoCiclo(),
                    ted,
                    tem,
                    sim.diasTranscurridos(),
                    montoPrincipal,
                    montoPrincipal,
                    sim.interesCompensatorio(),
                    sim.totalExigible(),
                    sim.totalExigible(),
                    List.of()
            );
        } else {
            if (plazo > cliente.getMaxMeses()) {
                throw new BusinessException("El plazo solicitado (" + plazo + " meses) excede el máximo autorizado para el cliente (" + cliente.getMaxMeses() + " meses).");
            }
            var sim = motor.simularCuotasFrances(montoPrincipal, ted, tem, plazo, fechaCompra, cliente.getDiaCorte(), cliente.getDiaPago());
            List<CuotaResponse> cuotas = sim.cronograma().stream()
                    .map(c -> new CuotaResponse(null, c.numeroCuota(), c.fechaVencimiento(),
                            c.saldoInicial(), c.cuotaFija(), c.interes(), c.amortizacion(), c.saldoFinal(), "PRELIMINAR"))
                    .toList();
            return new SimulacionResponse(
                    cliente.getIdCliente(),
                    cliente.getNombreCompleto(),
                    cliente.getMoneda(),
                    cliente.getLimiteCredito(),
                    cliente.getSaldoUtilizado(),
                    disponible,
                    excedeLimite,
                    "CUOTAS_FRANCES",
                    plazo,
                    fechaCompra,
                    sim.fechaPagoCiclo(),
                    ted,
                    tem,
                    sim.diasGraciaTotal(),
                    montoPrincipal,
                    sim.montoCapitalizado(),
                    sim.totalIntereses(),
                    sim.cuotaConstante(),
                    sim.totalAPagar(),
                    cuotas
            );
        }
    }

    @Transactional
    public FiadoResponse registrar(FiadoRequest req, UsuarioPrincipal principal) {
        return registrar(req, principal.requireTienda());
    }

    @Transactional
    public FiadoResponse registrar(FiadoRequest req, Integer idTienda) {
        Cliente cliente = clienteRepository.bloquearPorIdYTienda(req.idCliente(), idTienda)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));

        if (!Boolean.TRUE.equals(cliente.getEstadoActivo())) {
            throw new BusinessException("El cliente se encuentra inactivo y no puede registrar nuevas compras al fiado.");
        }

        MontoYDetalles md = calcularMontoPrincipal(req, cliente, idTienda, true);
        BigDecimal montoPrincipal = md.montoTotal();

        // US05: Validación estricta de límite de crédito
        BigDecimal nuevoSaldo = cliente.getSaldoUtilizado().add(montoPrincipal);
        if (nuevoSaldo.compareTo(cliente.getLimiteCredito()) > 0) {
            BigDecimal disponible = cliente.getCreditoDisponible();
            throw new BusinessException(String.format(
                    "Límite de crédito excedido. Monto solicitado: %s %.2f, Crédito disponible: %s %.2f.",
                    cliente.getMoneda(), montoPrincipal, cliente.getMoneda(), disponible
            ));
        }

        LocalDate fechaCompra = fechaCompra(req);
        int plazo = plazo(req);

        BigDecimal ted = ted(cliente);
        BigDecimal tem = motor.calcularTEM(ted);

        Fiado fiado = Fiado.builder()
                .cliente(cliente)
                .tienda(cliente.getTienda())
                .fechaHoraCompra(LocalDateTime.of(fechaCompra, LocalTime.of(12, 0)))
                .modalidadPago(req.modalidadPago().toUpperCase())
                .plazoMeses(plazo)
                .montoPrincipal(montoPrincipal)
                .tasaCompensatoriaAplicada(cliente.getTasaCompensatoria())
                .tedAplicada(ted)
                .estado("ACTIVO")
                .build();

        if ("FIN_MES".equalsIgnoreCase(req.modalidadPago())) {
            var sim = motor.simularFinMes(montoPrincipal, ted, fechaCompra, cliente.getDiaCorte(), cliente.getDiaPago());
            fiado.setDiasGraciaTotal(sim.diasTranscurridos());
            fiado.setMontoCapitalizado(montoPrincipal);
            fiado.setFechaPagoCiclo(sim.fechaPagoCiclo());
        } else {
            if (plazo > cliente.getMaxMeses()) {
                throw new BusinessException("El plazo solicitado excede el máximo autorizado (" + cliente.getMaxMeses() + " meses).");
            }
            var sim = motor.simularCuotasFrances(montoPrincipal, ted, tem, plazo, fechaCompra, cliente.getDiaCorte(), cliente.getDiaPago());
            fiado.setDiasGraciaTotal(sim.diasGraciaTotal());
            fiado.setMontoCapitalizado(sim.montoCapitalizado());
            fiado.setFechaPagoCiclo(sim.fechaPagoCiclo());

            for (var c : sim.cronograma()) {
                CronogramaPago cuota = CronogramaPago.builder()
                        .fiado(fiado)
                        .numeroCuota(c.numeroCuota())
                        .fechaVencimiento(c.fechaVencimiento())
                        .saldoInicial(c.saldoInicial())
                        .cuotaFija(c.cuotaFija())
                        .interes(c.interes())
                        .amortizacion(c.amortizacion())
                        .saldoFinal(c.saldoFinal())
                        .estado("PENDIENTE")
                        .build();
                fiado.getCronograma().add(cuota);
            }
        }

        validarCiclosAbiertos(fiado);

        for (DetalleFiado det : md.detalles()) {
            det.setFiado(fiado);
            fiado.getDetalles().add(det);
        }

        cliente.setSaldoUtilizado(nuevoSaldo);

        return toResponse(fiadoRepository.save(fiado));
    }

    private LocalDate fechaCompra(FiadoRequest req) {
        return req.fechaCompra() != null ? req.fechaCompra() : LocalDate.now();
    }

    private int plazo(FiadoRequest req) {
        boolean enCuotas = "CUOTAS_FRANCES".equalsIgnoreCase(req.modalidadPago());
        return enCuotas && req.plazoMeses() != null ? req.plazoMeses() : 1;
    }

    private BigDecimal ted(Cliente cliente) {
        return motor.calcularTED(
                cliente.getTipoTasa(),
                cliente.getPeriodoTasa(),
                cliente.getCapitalizacionDias(),
                cliente.getTasaCompensatoria()
        );
    }

    /** Un ciclo ya liquidado no puede recibir deuda nueva (pago único todo o nada). */
    private void validarCiclosAbiertos(Fiado fiado) {
        List<LocalDate> vencimientos = "FIN_MES".equals(fiado.getModalidadPago())
                ? List.of(fiado.getFechaPagoCiclo())
                : fiado.getCronograma().stream().map(CronogramaPago::getFechaVencimiento).toList();
        for (LocalDate f : vencimientos) {
            estadoCuentaRepository.findByClienteIdClienteAndPeriodoMesAndPeriodoAnio(
                    fiado.getCliente().getIdCliente(), f.getMonthValue(), f.getYear())
                    .filter(e -> "PAGADO".equals(e.getEstado()))
                    .ifPresent(e -> {
                        throw new BusinessException("El ciclo " + e.getPeriodoMes() + "/" + e.getPeriodoAnio()
                                + " del cliente ya está pagado y no admite nuevas compras.");
                    });
        }
    }

    private MontoYDetalles calcularMontoPrincipal(FiadoRequest req, Cliente cliente, Integer idTienda, boolean validarModalidadProducto) {
        if (req.items() == null || req.items().isEmpty()) {
            if (req.montoDirecto() == null || req.montoDirecto().signum() <= 0) {
                throw new BusinessException("Debe seleccionar al menos un producto o ingresar un monto válido.");
            }
            return new MontoYDetalles(req.montoDirecto().setScale(2, RoundingMode.HALF_UP), List.of());
        }

        // El catálogo está en soles: para un cliente en dólares se divide entre el tipo de cambio
        boolean enDolares = "USD".equals(cliente.getMoneda());
        if (enDolares && req.tipoCambio() == null) {
            throw new BusinessException("Ingrese el tipo de cambio para vender productos a un cliente en dólares.");
        }
        BigDecimal tipoCambio = enDolares ? req.tipoCambio() : BigDecimal.ONE;

        List<DetalleFiado> detalles = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (ItemCompraRequest item : req.items()) {
            ProductoServicio prod = productoRepository.findByIdProductoAndTiendaIdTienda(item.idProducto(), idTienda)
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + item.idProducto()));
            if (!Boolean.TRUE.equals(prod.getEstadoActivo())) {
                throw new BusinessException("El producto '" + prod.getNombre() + "' está inactivo.");
            }
            if (validarModalidadProducto) {
                validarModalidad(prod, req.modalidadPago());
            }

            BigDecimal subtotal = prod.getPrecioCredito().multiply(item.cantidad()).divide(tipoCambio, 2, RoundingMode.HALF_UP);
            total = total.add(subtotal);
            detalles.add(DetalleFiado.builder()
                    .producto(prod)
                    .cantidad(item.cantidad())
                    .precioUnitarioCredito(prod.getPrecioCredito().divide(tipoCambio, 2, RoundingMode.HALF_UP))
                    .subtotal(subtotal)
                    .build());
        }
        return new MontoYDetalles(total, detalles);
    }

    private void validarModalidad(ProductoServicio prod, String modalidad) {
        if ("FIN_MES".equalsIgnoreCase(modalidad) && !Boolean.TRUE.equals(prod.getPermiteFinMes())) {
            throw new BusinessException("El producto '" + prod.getNombre() + "' no admite modalidad Fin de Mes.");
        }
        if ("CUOTAS_FRANCES".equalsIgnoreCase(modalidad) && !Boolean.TRUE.equals(prod.getPermiteCuotas())) {
            throw new BusinessException("El producto '" + prod.getNombre() + "' no admite modalidad Cuotas.");
        }
    }

    public FiadoResponse toResponse(Fiado f) {
        List<DetalleResponse> dets = f.getDetalles().stream()
                .map(d -> new DetalleResponse(
                        d.getProducto().getIdProducto(),
                        d.getProducto().getCodigo(),
                        d.getProducto().getNombre(),
                        d.getCantidad(),
                        d.getPrecioUnitarioCredito(),
                        d.getSubtotal()
                )).toList();

        List<CuotaResponse> cuotas = f.getCronograma().stream()
                .map(c -> new CuotaResponse(
                        c.getIdCuota(),
                        c.getNumeroCuota(),
                        c.getFechaVencimiento(),
                        c.getSaldoInicial(),
                        c.getCuotaFija(),
                        c.getInteres(),
                        c.getAmortizacion(),
                        c.getSaldoFinal(),
                        c.getEstado()
                )).toList();

        return new FiadoResponse(
                f.getIdFiado(),
                f.getTienda().getNombreComercial(),
                f.getCliente().getIdCliente(),
                f.getCliente().getNombreCompleto(),
                f.getCliente().getDni(),
                f.getCliente().getMoneda(),
                f.getFechaHoraCompra(),
                f.getModalidadPago(),
                f.getPlazoMeses(),
                f.getMontoPrincipal(),
                f.getDiasGraciaTotal(),
                f.getMontoCapitalizado(),
                f.getTasaCompensatoriaAplicada(),
                f.getEstado(),
                f.getFechaPagoCiclo(),
                dets,
                cuotas
        );
    }

    private record MontoYDetalles(BigDecimal montoTotal, List<DetalleFiado> detalles) {}
}
