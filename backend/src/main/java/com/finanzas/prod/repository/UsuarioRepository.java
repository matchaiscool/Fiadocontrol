package com.finanzas.prod.repository;

import com.finanzas.prod.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByEmail(String email);
    boolean existsByIdUsuarioAndEstadoActivoTrue(Integer idUsuario);

    @Query("select u from Usuario u where u.idUsuario = :idUsuario or exists "
            + "(select 1 from Cliente c where c.usuario = u and c.tienda.idTienda = :idTienda)")
    List<Usuario> findVisibles(@Param("idUsuario") Integer idUsuario, @Param("idTienda") Integer idTienda);

    boolean existsByEmail(String email);
    boolean existsByUsername(String username);

    /** Usuarios cliente activos que aún no pertenecen a la tienda. */
    @Query("select u from Usuario u where u.rol = com.finanzas.prod.model.Rol.CLIENTE and u.estadoActivo = true and not exists "
            + "(select 1 from Cliente c where c.usuario = u and c.tienda.idTienda = :idTienda) order by u.nombres, u.apellidos")
    List<Usuario> findDisponibles(@Param("idTienda") Integer idTienda);
}
