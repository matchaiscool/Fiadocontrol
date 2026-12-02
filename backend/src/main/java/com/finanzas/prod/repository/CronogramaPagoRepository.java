package com.finanzas.prod.repository;

import com.finanzas.prod.model.CronogramaPago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

import java.util.List;

public interface CronogramaPagoRepository extends JpaRepository<CronogramaPago, Integer> {
    List<CronogramaPago> findByFiadoIdFiadoOrderByNumeroCuotaAsc(Integer idFiado);
    List<CronogramaPago> findByEstadoCuentaIdEstadoCuentaOrderByFiadoFechaHoraCompraAsc(Integer idEstadoCuenta);
    List<CronogramaPago> findByFiadoClienteIdClienteAndEstadoAndEstadoCuentaIsNullAndFechaVencimientoBetween(
            Integer idCliente, String estado, LocalDate desde, LocalDate hasta);

    @Query("select distinct c.fiado.cliente.idCliente from CronogramaPago c where c.fiado.tienda.idTienda = :idTienda "
            + "and c.estado <> 'PAGADO' and c.fechaVencimiento < :hoy")
    List<Integer> clientesConCuotaVencida(@Param("idTienda") Integer idTienda, @Param("hoy") LocalDate hoy);

    List<CronogramaPago> findByFiadoClienteIdClienteAndEstado(Integer idCliente, String estado);
}
