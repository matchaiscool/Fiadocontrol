package com.finanzas.prod.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pagos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pago")
    private Integer idPago;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_estado_cuenta", nullable = false)
    private EstadoCuenta estadoCuenta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cuota")
    private CronogramaPago cuota;

    @Column(name = "fecha_pago", nullable = false)
    private LocalDateTime fechaPago;

    @Column(name = "dias_mora", nullable = false)
    private Integer diasMora;

    @Column(name = "monto_mora_pagado", nullable = false, precision = 12, scale = 2)
    private BigDecimal montoMoraPagado;

    @Column(name = "monto_interes_pagado", nullable = false, precision = 12, scale = 2)
    private BigDecimal montoInteresPagado;

    @Column(name = "monto_capital_pagado", nullable = false, precision = 12, scale = 2)
    private BigDecimal montoCapitalPagado;

    @Column(name = "monto_total_pagado", nullable = false, precision = 12, scale = 2)
    private BigDecimal montoTotalPagado;

    @Column(name = "metodo_pago", nullable = false, length = 30)
    private String metodoPago;
}
