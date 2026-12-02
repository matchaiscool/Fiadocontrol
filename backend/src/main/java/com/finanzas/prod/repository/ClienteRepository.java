package com.finanzas.prod.repository;

import com.finanzas.prod.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Integer> {
    List<Cliente> findByTiendaIdTiendaOrderByIdClienteDesc(Integer idTienda);
    Optional<Cliente> findByIdClienteAndTiendaIdTienda(Integer idCliente, Integer idTienda);
    Optional<Cliente> findByUsuarioIdUsuario(Integer idUsuario);
    boolean existsByTiendaIdTiendaAndDni(Integer idTienda, String dni);
    long countByTiendaIdTienda(Integer idTienda);
}
