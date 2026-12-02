package com.finanzas.prod.service;

import com.finanzas.prod.dto.PagoDtos.PagoRequest;
import com.finanzas.prod.exception.BusinessException;
import com.finanzas.prod.model.*;
import com.finanzas.prod.repository.*;
import com.finanzas.prod.security.UsuarioPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PagoServiceTest {

    private final PagoRepository pagos = mock(PagoRepository.class);
    private final EstadoCuentaRepository estados = mock(EstadoCuentaRepository.class);
    private final ClienteRepository clientes = mock(ClienteRepository.class);
    private final FiadoRepository fiados = mock(FiadoRepository.class);
    private final CronogramaPagoRepository cuotas = mock(CronogramaPagoRepository.class);
    private final EstadoCuentaService estadoService =
            new EstadoCuentaService(estados, clientes, fiados, cuotas, new MotorFinancieroService());
    private final PagoService service = new PagoService(pagos, estados, estadoService, clientes, fiados, cuotas);
    private final UsuarioPrincipal admin =
            new UsuarioPrincipal(2, "t", "t", "", Rol.ADMIN_TIENDA, 1, "A", "B", true);

    private Cliente cliente;
    private EstadoCuenta estado;
    private Fiado fiado;

    @BeforeEach
    void juegoDeDatos3() {
        cliente = Cliente.builder().idCliente(3).nombres("Carlos").apellidos("R")
                .saldoUtilizado(new BigDecimal("500.00")).tasaMoratoria(new BigDecimal("0.12")).build();
        estado = EstadoCuenta.builder().idEstadoCuenta(1).cliente(cliente)
                .fechaCorte(LocalDate.of(2026, 9, 20)).fechaPagoPactada(LocalDate.of(2026, 9, 26))
                .totalCapital(new BigDecimal("500.00")).totalInteresCompensatorio(new BigDecimal("5.86")).build();
        fiado = Fiado.builder().montoPrincipal(new BigDecimal("500.00")).build();
        when(estados.buscarIdCliente(1, 1)).thenReturn(Optional.of(3));
        when(clientes.bloquearPorIdYTienda(3, 1)).thenReturn(Optional.of(cliente));
        when(estados.findByIdEstadoCuentaAndTiendaIdTienda(1, 1)).thenReturn(Optional.of(estado));
        when(fiados.findByEstadoCuentaIdEstadoCuentaOrderByFechaHoraCompraAsc(1)).thenReturn(List.of(fiado));
        when(pagos.save(any())).thenAnswer(i -> i.getArgument(0));
    }

    private PagoRequest pago(String monto) {
        return new PagoRequest(1, new BigDecimal(monto), "EFECTIVO", LocalDate.of(2026, 10, 6));
    }

    @Test
    void imputaMoraInteresCapitalYLiberaLinea() {
        var res = service.registrar(pago("507.55"), admin);
        assertEquals(10, res.diasMora());
        assertEquals(new BigDecimal("1.69"), res.montoMoraPagado());
        assertEquals(new BigDecimal("5.86"), res.montoInteresPagado());
        assertEquals(new BigDecimal("500.00"), res.montoCapitalPagado());
        assertEquals("PAGADO", estado.getEstado());
        assertEquals("PAGADO", fiado.getEstado());
        assertEquals(0, cliente.getSaldoUtilizado().signum());
    }

    @Test
    void rechazaPagoParcialExcedenteYDoble() {
        assertThrows(BusinessException.class, () -> service.registrar(pago("100.00"), admin));
        assertThrows(BusinessException.class, () -> service.registrar(pago("507.56"), admin));
        assertEquals("EMITIDO", estado.getEstado());
        service.registrar(pago("507.55"), admin);
        assertThrows(BusinessException.class, () -> service.registrar(pago("507.55"), admin));
        verify(pagos, times(1)).save(any());
    }

    @Test
    void cuotasLiberanExactamenteElPrincipal() {
        Fiado f = Fiado.builder().montoPrincipal(new BigDecimal("900.00")).montoCapitalizado(new BigDecimal("906.62")).build();
        String[] saldos = {"906.62", "610.44", "308.28", "0.00"};
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < 3; i++) {
            total = total.add(service.principalDeCuota(CronogramaPago.builder().fiado(f)
                    .saldoInicial(new BigDecimal(saldos[i])).saldoFinal(new BigDecimal(saldos[i + 1])).build()));
        }
        assertEquals(new BigDecimal("900.00"), total);
    }
}
