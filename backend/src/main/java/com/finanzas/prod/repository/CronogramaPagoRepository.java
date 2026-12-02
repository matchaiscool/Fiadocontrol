package com.finanzas.prod.repository;

import com.finanzas.prod.model.CronogramaPago;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CronogramaPagoRepository extends JpaRepository<CronogramaPago, Integer> {
    List<CronogramaPago> findByFiadoIdFiadoOrderByNumeroCuotaAsc(Integer idFiado);
    List<CronogramaPago> findByFiadoClienteIdClienteAndEstado(Integer idCliente, String estado);
}
