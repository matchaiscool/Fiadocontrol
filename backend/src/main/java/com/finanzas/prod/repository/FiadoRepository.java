package com.finanzas.prod.repository;

import com.finanzas.prod.model.Fiado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FiadoRepository extends JpaRepository<Fiado, Integer> {
    List<Fiado> findByTiendaIdTiendaOrderByIdFiadoDesc(Integer idTienda);
    List<Fiado> findByClienteIdClienteOrderByFechaHoraCompraDesc(Integer idCliente);
    Optional<Fiado> findByIdFiadoAndTiendaIdTienda(Integer idFiado, Integer idTienda);
    long countByTiendaIdTiendaAndEstado(Integer idTienda, String estado);
}
