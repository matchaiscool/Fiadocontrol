package com.finanzas.prod.security;

import com.finanzas.prod.exception.BusinessException;
import com.finanzas.prod.model.Rol;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
@AllArgsConstructor
public class UsuarioPrincipal implements UserDetails {

    private final Integer idUsuario;
    private final String username;
    private final String email;
    private final String passwordHash;
    private final Rol rol;
    private final Integer idTienda;
    private final String nombres;
    private final String apellidos;
    private final boolean activo;

    public Integer requireTienda() {
        if (idTienda == null) {
            throw new BusinessException("El usuario no está asociado a un comercio.");
        }
        return idTienda;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return activo;
    }
}
