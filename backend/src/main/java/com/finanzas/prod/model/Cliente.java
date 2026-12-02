package com.finanzas.prod.model;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "clientes",
       uniqueConstraints = @UniqueConstraint(name = "uq_cliente_dni_tienda", columnNames = {"id_tienda", "dni"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cliente")
    private Integer idCliente;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false, unique = true)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tienda", nullable = false)
    private Tienda tienda;

    @Column(nullable = false, length = 80)
    private String nombres;

    @Column(nullable = false, length = 80)
    private String apellidos;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(nullable = false, columnDefinition = "CHAR(8)")
    private String dni;

    @Column(nullable = false, length = 200)
    private String direccion;

    @Column(nullable = false, length = 15)
    private String telefono;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(nullable = false, columnDefinition = "CHAR(3)")
    @Builder.Default
    private String moneda = "PEN";

    @Column(name = "limite_credito", nullable = false, precision = 12, scale = 2)
    private BigDecimal limiteCredito;

    @Column(name = "saldo_utilizado", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal saldoUtilizado = BigDecimal.ZERO;

    @Column(name = "max_meses", nullable = false)
    @Builder.Default
    private Integer maxMeses = 12;

    @Column(name = "tipo_tasa", nullable = false, length = 10)
    private String tipoTasa; // NOMINAL | EFECTIVA

    @Column(name = "periodo_tasa", nullable = false, length = 10)
    private String periodoTasa; // ANUAL | MENSUAL

    @Column(name = "capitalizacion_dias", nullable = false)
    @Builder.Default
    private Integer capitalizacionDias = 1; // 1 = diaria, 30 = mensual

    @Column(name = "tasa_compensatoria", nullable = false, precision = 14, scale = 8)
    private BigDecimal tasaCompensatoria;

    @Column(name = "tasa_moratoria", nullable = false, precision = 14, scale = 8)
    private BigDecimal tasaMoratoria;

    @Column(name = "tipo_tasa_mora", nullable = false, length = 10)
    @Builder.Default
    private String tipoTasaMora = "NOMINAL";

    @Column(name = "periodo_tasa_mora", nullable = false, length = 10)
    @Builder.Default
    private String periodoTasaMora = "ANUAL";

    @Column(name = "capitalizacion_dias_mora", nullable = false)
    @Builder.Default
    private Integer capitalizacionDiasMora = 1;

    @Column(name = "dia_corte", nullable = false)
    private Integer diaCorte;

    @Column(name = "dia_pago", nullable = false)
    private Integer diaPago;

    @Column(name = "estado_activo", nullable = false)
    @Builder.Default
    private Boolean estadoActivo = true;

    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }

    public BigDecimal getCreditoDisponible() {
        return limiteCredito.subtract(saldoUtilizado);
    }
}
