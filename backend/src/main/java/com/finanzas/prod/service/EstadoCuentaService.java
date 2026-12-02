package com.finanzas.prod.service;

import com.finanzas.prod.dto.EstadoCuentaDtos.*;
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
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EstadoCuentaService {

    private final EstadoCuentaRepository estadoRepository;
    private final ClienteRepository clienteRepository;
    private final FiadoRepository fiadoRepository;
    private final CronogramaPagoRepository cuotaRepository;
    private final MotorFinancieroService motor;

    @Transactional(readOnly = true)
    public List<EstadoCuentaResponse> listar(Integer idCliente, UsuarioPrincipal principal) {
        return estadoRepository.findByTiendaIdTiendaOrderByFechaCorteDesc(requireTienda(principal)).stream()
                .filter(e -> idCliente == null || e.getCliente().getIdCliente().equals(idCliente))
                .map(e -> toResponse(e, List.of()))
                .toList();
    }

    @Transactional(readOnly = true)
    public EstadoCuentaResponse obtener(Integer id, UsuarioPrincipal principal) {
        return detallar(buscar(id, principal));
    }

    /**
     * Consolida compras FIN_MES y cuotas que vencen en el período. Si ya existe un estado sin pagar,
     * lo actualiza con las compras que falten (compras registradas después de la primera generación).
     */
    @Transactional
    public EstadoCuentaResponse generar(GenerarRequest req, UsuarioPrincipal principal) {
        Integer idTienda = requireTienda(principal);
        YearMonth periodo;
        if (req.anio() != null && req.mes() != null) {
            periodo = YearMonth.of(req.anio(), req.mes());
        } else if (req.fechaCorte() != null) {
            periodo = YearMonth.from(req.fechaCorte());
        } else {
            throw new BusinessException("Debe indicar el período (año y mes) o la fecha de corte.");
        }

        Cliente cliente = clienteRepository.bloquearPorIdYTienda(req.idCliente(), idTienda)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));
        EstadoCuenta estado = estadoRepository.findByClienteIdClienteAndPeriodoMesAndPeriodoAnio(
                cliente.getIdCliente(), periodo.getMonthValue(), periodo.getYear()).orElse(null);
        if (estado != null && "PAGADO".equals(estado.getEstado())) {
            throw new BusinessException("El estado de cuenta de este período ya fue pagado.");
        }

        List<Fiado> nuevosFiados = fiadoRepository
                .findByClienteIdClienteAndModalidadPagoAndEstadoAndEstadoCuentaIsNullAndFechaPagoCicloBetween(
                        cliente.getIdCliente(), "FIN_MES", "ACTIVO", periodo.atDay(1), periodo.atEndOfMonth());
        List<CronogramaPago> nuevasCuotas = cuotaRepository
                .findByFiadoClienteIdClienteAndEstadoAndEstadoCuentaIsNullAndFechaVencimientoBetween(
                        cliente.getIdCliente(), "PENDIENTE", periodo.atDay(1), periodo.atEndOfMonth());

        if (estado == null) {
            if (nuevosFiados.isEmpty() && nuevasCuotas.isEmpty()) {
                throw new BusinessException("El cliente no tiene compras ni cuotas exigibles en este período.");
            }
            estado = estadoRepository.save(EstadoCuenta.builder()
                    .cliente(cliente)
                    .tienda(cliente.getTienda())
                    .periodoMes(periodo.getMonthValue())
                    .periodoAnio(periodo.getYear())
                    .fechaCorte(motor.fechaEnMes(periodo.getYear(), periodo.getMonthValue(), cliente.getDiaCorte()))
                    .fechaPagoPactada(motor.fechaEnMes(periodo.getYear(), periodo.getMonthValue(), cliente.getDiaPago()))
                    .build());
        }
        for (Fiado f : nuevosFiados) f.setEstadoCuenta(estado);
        for (CronogramaPago c : nuevasCuotas) c.setEstadoCuenta(estado);
        fiadoRepository.saveAllAndFlush(nuevosFiados);
        cuotaRepository.saveAllAndFlush(nuevasCuotas);

        List<LineaResponse> lineas = construirLineas(estado);
        BigDecimal capital = lineas.stream().map(LineaResponse::capital).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal interes = lineas.stream().map(LineaResponse::interesCompensatorio).reduce(BigDecimal.ZERO, BigDecimal::add);
        estado.setTotalCapital(capital);
        estado.setTotalInteresCompensatorio(interes);
        estado.setMontoTotalExigible(capital.add(interes));
        return toResponse(estadoRepository.save(estado), lineas);
    }

    @Transactional(readOnly = true)
    public EvaluacionResponse evaluar(Integer id, LocalDate fechaEvaluacion, UsuarioPrincipal principal) {
        EstadoCuenta estado = buscar(id, principal);
        if ("PAGADO".equals(estado.getEstado())) {
            throw new BusinessException("El estado de cuenta ya fue pagado.");
        }
        return calcular(estado, fechaEvaluacion != null ? fechaEvaluacion : LocalDate.now());
    }

    /** I_mora = S_v * [(1 + TED_mora)^d - 1], con S_v = capital + interés compensatorio. */
    EvaluacionResponse calcular(EstadoCuenta e, LocalDate fecha) {
        if (fecha.isBefore(e.getFechaCorte())) {
            throw new BusinessException("La fecha de evaluación no puede ser anterior a la fecha de corte (" + e.getFechaCorte() + ").");
        }
        Cliente c = e.getCliente();
        BigDecimal tedMora = motor.calcularTED(c.getTipoTasaMora(), c.getPeriodoTasaMora(),
                c.getCapitalizacionDiasMora(), c.getTasaMoratoria());
        int dias = Math.max(0, motor.calcularDias30_360(e.getFechaPagoPactada(), fecha));
        BigDecimal saldo = e.getTotalCapital().add(e.getTotalInteresCompensatorio());
        BigDecimal mora = motor.calcularInteresCompuesto(saldo, tedMora, dias);
        return new EvaluacionResponse(e.getIdEstadoCuenta(), c.getMoneda(), e.getFechaPagoPactada(), fecha, dias,
                tedMora, saldo, mora, e.getTotalInteresCompensatorio(), e.getTotalCapital(), saldo.add(mora));
    }

    public EstadoCuentaResponse detallar(EstadoCuenta estado) {
        return toResponse(estado, construirLineas(estado));
    }

    private EstadoCuenta buscar(Integer id, UsuarioPrincipal principal) {
        return estadoRepository.findByIdEstadoCuentaAndTiendaIdTienda(id, requireTienda(principal))
                .orElseThrow(() -> new ResourceNotFoundException("Estado de cuenta no encontrado"));
    }

    private List<LineaResponse> construirLineas(EstadoCuenta estado) {
        List<LineaResponse> lineas = new ArrayList<>();
        for (Fiado f : fiadoRepository.findByEstadoCuentaIdEstadoCuentaOrderByFechaHoraCompraAsc(estado.getIdEstadoCuenta())) {
            LocalDate compra = f.getFechaHoraCompra().toLocalDate();
            int dias = Math.max(0, motor.calcularDias30_360(compra, f.getFechaPagoCiclo()));
            BigDecimal ted = ted(f);
            BigDecimal interes = motor.calcularInteresCompuesto(f.getMontoPrincipal(), ted, dias);
            lineas.add(new LineaResponse(f.getIdFiado(), null, "FIN_MES", compra, descripcion(f),
                    f.getMontoPrincipal(), dias, ted, interes, f.getMontoPrincipal(), f.getMontoPrincipal().add(interes)));
        }
        for (CronogramaPago q : cuotaRepository.findByEstadoCuentaIdEstadoCuentaOrderByFiadoFechaHoraCompraAsc(estado.getIdEstadoCuenta())) {
            Fiado f = q.getFiado();
            LocalDate compra = f.getFechaHoraCompra().toLocalDate();
            lineas.add(new LineaResponse(f.getIdFiado(), q.getIdCuota(), "CUOTA", compra,
                    descripcion(f) + " (cuota " + q.getNumeroCuota() + "/" + f.getPlazoMeses() + ")",
                    f.getMontoPrincipal(), motor.calcularDias30_360(compra, q.getFechaVencimiento()), ted(f),
                    q.getInteres(), q.getAmortizacion(), q.getCuotaFija()));
        }
        lineas.sort(Comparator.comparing(LineaResponse::fechaCompra).thenComparing(LineaResponse::idFiado));
        return lineas;
    }

    private BigDecimal ted(Fiado f) {
        if (f.getTedAplicada() != null) return f.getTedAplicada();
        Cliente c = f.getCliente(); // compras anteriores a la columna ted_aplicada
        return motor.calcularTED(c.getTipoTasa(), c.getPeriodoTasa(), c.getCapitalizacionDias(), f.getTasaCompensatoriaAplicada());
    }

    private String descripcion(Fiado f) {
        if (f.getDetalles().isEmpty()) return "Compra al fiado";
        return f.getDetalles().stream()
                .map(d -> d.getProducto().getNombre() + " x" + d.getCantidad().stripTrailingZeros().toPlainString())
                .collect(Collectors.joining(", "));
    }

    private Integer requireTienda(UsuarioPrincipal principal) {
        if (principal.getIdTienda() == null) {
            throw new BusinessException("El usuario no está asociado a un comercio.");
        }
        return principal.getIdTienda();
    }

    public EstadoCuentaResponse toResponse(EstadoCuenta e, List<LineaResponse> lineas) {
        Cliente c = e.getCliente();
        boolean vencido = "EMITIDO".equals(e.getEstado()) && LocalDate.now().isAfter(e.getFechaPagoPactada());
        return new EstadoCuentaResponse(e.getIdEstadoCuenta(), c.getIdCliente(), c.getNombres() + " " + c.getApellidos(),
                c.getDni(), c.getMoneda(), e.getPeriodoMes(), e.getPeriodoAnio(), e.getFechaCorte(), e.getFechaPagoPactada(),
                e.getTotalCapital(), e.getTotalInteresCompensatorio(), e.getTotalInteresMoratorio(),
                e.getMontoTotalExigible(), vencido ? "VENCIDO" : e.getEstado(), lineas);
    }
}
