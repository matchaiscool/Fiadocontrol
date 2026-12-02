package com.finanzas.prod.repository;

import com.finanzas.prod.model.Fiado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

import java.util.List;
import java.util.Optional;

public interface FiadoRepository extends JpaRepository<Fiado, Integer> {
    List<Fiado> findByTiendaIdTiendaOrderByIdFiadoDesc(Integer idTienda);
    List<Fiado> findByClienteUsuarioIdUsuarioOrderByFechaHoraCompraDesc(Integer idUsuario);
    Optional<Fiado> findByIdFiadoAndTiendaIdTienda(Integer idFiado, Integer idTienda);
    List<Fiado> findByEstadoCuentaIdEstadoCuentaOrderByFechaHoraCompraAsc(Integer idEstadoCuenta);
    List<Fiado> findByClienteIdClienteAndModalidadPagoAndEstadoAndEstadoCuentaIsNullAndFechaPagoCicloBetween(
            Integer idCliente, String modalidadPago, String estado, LocalDate desde, LocalDate hasta);
    List<Fiado> findTop5ByTiendaIdTiendaOrderByFechaHoraCompraDescIdFiadoDesc(Integer idTienda);

    @Query("select distinct f.cliente.idCliente from Fiado f where f.tienda.idTienda = :idTienda "
            + "and f.modalidadPago = 'FIN_MES' and f.estado <> 'PAGADO' and f.fechaPagoCiclo < :hoy")
    List<Integer> clientesConFinMesVencido(@Param("idTienda") Integer idTienda, @Param("hoy") LocalDate hoy);

    boolean existsByClienteIdCliente(Integer idCliente);
    long countByTiendaIdTiendaAndEstado(Integer idTienda, String estado);
}
