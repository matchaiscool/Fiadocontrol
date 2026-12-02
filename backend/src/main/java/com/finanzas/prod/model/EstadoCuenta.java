package com.finanzas.prod.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "estados_cuenta",
       uniqueConstraints = @UniqueConstraint(name = "uq_estado_cuenta_periodo", columnNames = {"id_cliente", "periodo_mes", "periodo_anio"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EstadoCuenta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_estado_cuenta")
    private Integer idEstadoCuenta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tienda", nullable = false)
    private Tienda tienda;

    @Column(name = "periodo_mes", nullable = false)
    private Integer periodoMes;

    @Column(name = "periodo_anio", nullable = false)
    private Integer periodoAnio;

    @Column(name = "fecha_corte", nullable = false)
    private LocalDate fechaCorte;

    @Column(name = "fecha_pago_pactada", nullable = false)
    private LocalDate fechaPagoPactada;

    @Column(name = "total_capital", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal totalCapital = BigDecimal.ZERO;

    @Column(name = "total_interes_compensatorio", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal totalInteresCompensatorio = BigDecimal.ZERO;

    @Column(name = "total_interes_moratorio", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal totalInteresMoratorio = BigDecimal.ZERO;

    @Column(name = "monto_total_exigible", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal montoTotalExigible = BigDecimal.ZERO;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String estado = "EMITIDO"; // EMITIDO | PAGADO | VENCIDO
}
