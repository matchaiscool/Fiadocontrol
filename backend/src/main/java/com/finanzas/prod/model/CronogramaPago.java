package com.finanzas.prod.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "cronograma_pagos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CronogramaPago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cuota")
    private Integer idCuota;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_fiado", nullable = false)
    private Fiado fiado;

    @Column(name = "numero_cuota", nullable = false)
    private Integer numeroCuota;

    @Column(name = "fecha_vencimiento", nullable = false)
    private LocalDate fechaVencimiento;

    @Column(name = "saldo_inicial", nullable = false, precision = 12, scale = 2)
    private BigDecimal saldoInicial;

    @Column(name = "cuota_fija", nullable = false, precision = 12, scale = 2)
    private BigDecimal cuotaFija;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal interes;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amortizacion;

    @Column(name = "saldo_final", nullable = false, precision = 12, scale = 2)
    private BigDecimal saldoFinal;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String estado = "PENDIENTE"; // PENDIENTE | PAGADO | VENCIDO

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_estado_cuenta")
    private EstadoCuenta estadoCuenta;
}
