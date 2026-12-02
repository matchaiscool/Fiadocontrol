package com.finanzas.prod.service;

import com.finanzas.prod.dto.ProductoDtos.*;
import com.finanzas.prod.exception.BusinessException;
import com.finanzas.prod.exception.ResourceNotFoundException;
import com.finanzas.prod.model.ProductoServicio;
import com.finanzas.prod.model.Tienda;
import com.finanzas.prod.repository.ProductoServicioRepository;
import com.finanzas.prod.repository.TiendaRepository;
import com.finanzas.prod.security.UsuarioPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoServicioRepository productoRepository;
    private final TiendaRepository tiendaRepository;

    public List<ProductoResponse> listar(UsuarioPrincipal principal, String q) {
        Integer idTienda = principal.requireTienda();
        List<ProductoServicio> lista = productoRepository.findByTiendaIdTiendaOrderByIdProductoDesc(idTienda);
        if (q != null && !q.isBlank()) {
            String term = q.trim().toLowerCase();
            lista = lista.stream()
                    .filter(p -> p.getNombre().toLowerCase().contains(term)
                            || p.getCodigo().toLowerCase().contains(term)
                            || (p.getMarca() != null && p.getMarca().toLowerCase().contains(term)))
                    .toList();
        }
        return lista.stream().map(this::toResponse).toList();
    }

    /** Productos activos de todas las tiendas activas. */
    @Transactional(readOnly = true)
    public List<ProductoResponse> catalogoGeneral() {
        return productoRepository.findByEstadoActivoTrueAndTiendaEstadoActivoTrueOrderByNombreAsc()
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest req, UsuarioPrincipal principal) {
        Integer idTienda = principal.requireTienda();
        validarModalidad(req);
        if (productoRepository.existsByTiendaIdTiendaAndCodigoIgnoreCase(idTienda, req.codigo().trim())) {
            throw new BusinessException("Ya existe un producto con el código " + req.codigo() + " en su comercio.");
        }
        Tienda tienda = tiendaRepository.findById(idTienda)
                .orElseThrow(() -> new ResourceNotFoundException("Comercio no encontrado"));

        ProductoServicio p = ProductoServicio.builder()
                .tienda(tienda)
                .codigo(req.codigo().trim().toUpperCase())
                .nombre(req.nombre().trim())
                .descripcion(req.descripcion())
                .marca(req.marca())
                .proveedor(req.proveedor())
                .unidadMedida(req.unidadMedida().trim())
                .imagenUrl(req.imagenUrl())
                .precioContado(req.precioContado())
                .precioCredito(req.precioCredito())
                .permiteFinMes(req.permiteFinMes())
                .permiteCuotas(req.permiteCuotas())
                .estadoActivo(req.estadoActivo() != null ? req.estadoActivo() : true)
                .build();

        return toResponse(productoRepository.save(p));
    }

    @Transactional
    public ProductoResponse actualizar(Integer id, ProductoRequest req, UsuarioPrincipal principal) {
        Integer idTienda = principal.requireTienda();
        validarModalidad(req);
        ProductoServicio p = buscar(id, idTienda);

        String nuevoCodigo = req.codigo().trim().toUpperCase();
        if (!p.getCodigo().equalsIgnoreCase(nuevoCodigo)
                && productoRepository.existsByTiendaIdTiendaAndCodigoIgnoreCase(idTienda, nuevoCodigo)) {
            throw new BusinessException("Ya existe otro producto con el código " + nuevoCodigo);
        }

        p.setCodigo(nuevoCodigo);
        p.setNombre(req.nombre().trim());
        p.setDescripcion(req.descripcion());
        p.setMarca(req.marca());
        p.setProveedor(req.proveedor());
        p.setUnidadMedida(req.unidadMedida().trim());
        p.setImagenUrl(req.imagenUrl());
        p.setPrecioContado(req.precioContado());
        p.setPrecioCredito(req.precioCredito());
        p.setPermiteFinMes(req.permiteFinMes());
        p.setPermiteCuotas(req.permiteCuotas());
        if (req.estadoActivo() != null) {
            p.setEstadoActivo(req.estadoActivo());
        }
        return toResponse(productoRepository.save(p));
    }

    @Transactional
    public ProductoResponse cambiarEstado(Integer id, UsuarioPrincipal principal) {
        ProductoServicio p = buscar(id, principal.requireTienda());
        p.setEstadoActivo(!Boolean.TRUE.equals(p.getEstadoActivo()));
        return toResponse(productoRepository.save(p));
    }

    private ProductoServicio buscar(Integer id, Integer idTienda) {
        return productoRepository.findByIdProductoAndTiendaIdTienda(id, idTienda)
                .orElseThrow(() -> new ResourceNotFoundException("Producto o servicio no encontrado"));
    }

    private void validarModalidad(ProductoRequest req) {
        if (!Boolean.TRUE.equals(req.permiteFinMes()) && !Boolean.TRUE.equals(req.permiteCuotas())) {
            throw new BusinessException("Debe habilitar al menos una modalidad de pago (Fin de mes o Cuotas).");
        }
    }

    private ProductoResponse toResponse(ProductoServicio p) {
        return new ProductoResponse(
                p.getIdProducto(),
                p.getTienda().getIdTienda(),
                p.getTienda().getNombreComercial(),
                p.getCodigo(),
                p.getNombre(),
                p.getDescripcion(),
                p.getMarca(),
                p.getProveedor(),
                p.getUnidadMedida(),
                p.getImagenUrl(),
                p.getPrecioContado(),
                p.getPrecioCredito(),
                p.getPermiteFinMes(),
                p.getPermiteCuotas(),
                p.getEstadoActivo()
        );
    }
}
