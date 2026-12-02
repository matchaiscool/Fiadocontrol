package com.finanzas.prod.repository;

import com.finanzas.prod.model.EstadoCuenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EstadoCuentaRepository extends JpaRepository<EstadoCuenta, Integer> {
    List<EstadoCuenta> findByTiendaIdTiendaOrderByFechaCorteDesc(Integer idTienda);
    List<EstadoCuenta> findByTiendaIdTiendaAndClienteIdClienteOrderByFechaCorteDesc(Integer idTienda, Integer idCliente);
    List<EstadoCuenta> findByClienteUsuarioIdUsuarioOrderByFechaCorteDesc(Integer idUsuario);
    Optional<EstadoCuenta> findByIdEstadoCuentaAndTiendaIdTienda(Integer id, Integer idTienda);
    Optional<EstadoCuenta> findByIdEstadoCuentaAndClienteUsuarioIdUsuario(Integer id, Integer idUsuario);
    Optional<EstadoCuenta> findByClienteIdClienteAndPeriodoMesAndPeriodoAnio(Integer idCliente, Integer mes, Integer anio);

    @Query("select e.cliente.idCliente from EstadoCuenta e where e.idEstadoCuenta = :id and e.tienda.idTienda = :idTienda")
    Optional<Integer> buscarIdCliente(@Param("id") Integer id, @Param("idTienda") Integer idTienda);
}
