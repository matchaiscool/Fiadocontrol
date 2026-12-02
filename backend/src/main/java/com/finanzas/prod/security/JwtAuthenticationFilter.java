package com.finanzas.prod.security;

import com.finanzas.prod.model.Rol;
import com.finanzas.prod.repository.UsuarioRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UsuarioRepository usuarioRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            Claims claims = jwtUtil.parseToken(token).orElse(null);
            if (claims != null && SecurityContextHolder.getContext().getAuthentication() == null
                    && usuarioRepository.existsByIdUsuarioAndEstadoActivoTrue(claims.get("idUsuario", Integer.class))) {
                Integer idUsuario = claims.get("idUsuario", Integer.class);
                String email = claims.getSubject();
                Rol rol = Rol.valueOf(claims.get("rol", String.class));
                Integer idTienda = claims.get("idTienda", Integer.class);
                String nombres = claims.get("nombres", String.class);
                String apellidos = claims.get("apellidos", String.class);

                UsuarioPrincipal principal = new UsuarioPrincipal(
                        idUsuario, email, email, "", rol, idTienda, nombres, apellidos, true
                );
                UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                        principal, null, principal.getAuthorities()
                );
                auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        }
        filterChain.doFilter(request, response);
    }
}
