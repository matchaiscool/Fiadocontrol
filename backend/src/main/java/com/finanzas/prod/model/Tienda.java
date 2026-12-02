package com.finanzas.prod.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tiendas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tienda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tienda")
    private Integer idTienda;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario_admin", nullable = false, unique = true)
    private Usuario usuarioAdmin;

    @Column(name = "nombre_comercial", nullable = false, length = 120)
    private String nombreComercial;

    @Column(name = "giro_negocio", nullable = false, length = 60)
    private String giroNegocio;

    @Column(name = "ruc_comerciante", nullable = false, unique = true, columnDefinition = "CHAR(11)")
    private String rucComerciante;

    @Column(name = "dni_comerciante", nullable = false, columnDefinition = "CHAR(8)")
    private String dniComerciante;

    @Column(nullable = false, length = 200)
    private String direccion;

    @Column(nullable = false, length = 15)
    private String telefono;

    @Column(name = "estado_activo", nullable = false)
    @Builder.Default
    private Boolean estadoActivo = true;
}
