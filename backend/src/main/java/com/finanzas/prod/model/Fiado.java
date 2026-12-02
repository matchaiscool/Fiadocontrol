package com.finanzas.prod.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "fiados")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Fiado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_fiado")
    private Integer idFiado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tienda", nullable = false)
    private Tienda tienda;

    @Column(name = "fecha_hora_compra", nullable = false)
    @Builder.Default
    private LocalDateTime fechaHoraCompra = LocalDateTime.now();

    @Column(name = "modalidad_pago", nullable = false, length = 20)
    private String modalidadPago; // FIN_MES | CUOTAS_FRANCES

    @Column(name = "plazo_meses", nullable = false)
    @Builder.Default
    private Integer plazoMeses = 1;

    @Column(name = "monto_principal", nullable = false, precision = 12, scale = 2)
    private BigDecimal montoPrincipal;

    @Column(name = "dias_gracia_total", nullable = false)
    @Builder.Default
    private Integer diasGraciaTotal = 0;

    @Column(name = "monto_capitalizado", nullable = false, precision = 12, scale = 2)
    private BigDecimal montoCapitalizado;

    @Column(name = "tasa_compensatoria_aplicada", nullable = false, precision = 14, scale = 8)
    private BigDecimal tasaCompensatoriaAplicada;

    /** TED (7 decimales) congelada al registrar la compra. */
    @Column(name = "ted_aplicada", precision = 10, scale = 7)
    private BigDecimal tedAplicada;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String estado = "ACTIVO"; // ACTIVO | PAGADO | VENCIDO

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_estado_cuenta")
    private EstadoCuenta estadoCuenta;

    @Column(name = "fecha_pago_ciclo", nullable = false)
    private LocalDate fechaPagoCiclo;

    @OneToMany(mappedBy = "fiado", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DetalleFiado> detalles = new ArrayList<>();

    @OneToMany(mappedBy = "fiado", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("numeroCuota ASC")
    @Builder.Default
    private List<CronogramaPago> cronograma = new ArrayList<>();
}
