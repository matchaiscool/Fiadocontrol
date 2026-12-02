package com.finanzas.prod.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "productos_servicios",
       uniqueConstraints = @UniqueConstraint(name = "uq_producto_codigo_tienda", columnNames = {"id_tienda", "codigo"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductoServicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Integer idProducto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tienda", nullable = false)
    private Tienda tienda;

    @Column(nullable = false, length = 30)
    private String codigo;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(length = 60)
    private String marca;

    @Column(length = 100)
    private String proveedor;

    @Column(name = "unidad_medida", nullable = false, length = 30)
    private String unidadMedida;

    @Column(name = "imagen_url", columnDefinition = "TEXT")
    private String imagenUrl;

    @Column(name = "precio_contado", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioContado;

    @Column(name = "precio_credito", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioCredito;

    @Column(name = "permite_fin_mes", nullable = false)
    @Builder.Default
    private Boolean permiteFinMes = true;

    @Column(name = "permite_cuotas", nullable = false)
    @Builder.Default
    private Boolean permiteCuotas = true;

    @Column(name = "estado_activo", nullable = false)
    @Builder.Default
    private Boolean estadoActivo = true;
}
