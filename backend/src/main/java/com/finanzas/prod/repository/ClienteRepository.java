package com.finanzas.prod.repository;

import com.finanzas.prod.model.Cliente;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Integer> {
    List<Cliente> findByTiendaIdTiendaOrderByIdClienteDesc(Integer idTienda);
    Optional<Cliente> findByIdClienteAndTiendaIdTienda(Integer idCliente, Integer idTienda);
    List<Cliente> findByUsuarioIdUsuarioOrderByIdClienteAsc(Integer idUsuario);
    Optional<Cliente> findByUsuarioIdUsuarioAndTiendaIdTienda(Integer idUsuario, Integer idTienda);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Cliente c where c.idCliente = :id and c.tienda.idTienda = :idTienda")
    Optional<Cliente> bloquearPorIdYTienda(@Param("id") Integer id, @Param("idTienda") Integer idTienda);

    boolean existsByTiendaIdTiendaAndDni(Integer idTienda, String dni);
    long countByTiendaIdTienda(Integer idTienda);
}
