package com.finanzas.prod.repository;

import com.finanzas.prod.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByEmail(String email);
    Optional<Usuario> findByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);

    @Query(value = "SELECT id_tienda FROM clientes WHERE id_usuario = :idUsuario LIMIT 1", nativeQuery = true)
    Optional<Integer> findClienteTiendaIdByUsuarioId(@Param("idUsuario") Integer idUsuario);
}
