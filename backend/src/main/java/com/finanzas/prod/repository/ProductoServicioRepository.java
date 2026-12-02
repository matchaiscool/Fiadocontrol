package com.finanzas.prod.repository;

import com.finanzas.prod.model.ProductoServicio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductoServicioRepository extends JpaRepository<ProductoServicio, Integer> {
    List<ProductoServicio> findByTiendaIdTiendaOrderByIdProductoDesc(Integer idTienda);
    List<ProductoServicio> findByEstadoActivoTrueAndTiendaEstadoActivoTrueOrderByNombreAsc();
    boolean existsByTiendaIdTiendaAndCodigoIgnoreCase(Integer idTienda, String codigo);
    Optional<ProductoServicio> findByIdProductoAndTiendaIdTienda(Integer idProducto, Integer idTienda);
}
