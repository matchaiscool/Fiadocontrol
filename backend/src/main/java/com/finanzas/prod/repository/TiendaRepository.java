package com.finanzas.prod.repository;

import com.finanzas.prod.model.Tienda;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TiendaRepository extends JpaRepository<Tienda, Integer> {
    boolean existsByRucComerciante(String rucComerciante);
    Optional<Tienda> findByUsuarioAdminIdUsuario(Integer idUsuario);
}
