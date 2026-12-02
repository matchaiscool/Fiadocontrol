package com.finanzas.prod.repository;

import com.finanzas.prod.model.Pago;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PagoRepository extends JpaRepository<Pago, Integer> {
    List<Pago> findByEstadoCuentaTiendaIdTiendaOrderByIdPagoDesc(Integer idTienda);
    List<Pago> findTop5ByEstadoCuentaTiendaIdTiendaOrderByFechaPagoDescIdPagoDesc(Integer idTienda);
    Optional<Pago> findFirstByEstadoCuentaIdEstadoCuenta(Integer idEstadoCuenta);
}
