package com.taller.inventario.service;

import com.taller.inventario.exception.ConflictoException;
import com.taller.inventario.exception.RecursoNoEncontradoException;
import com.taller.inventario.model.Producto;
import com.taller.inventario.repository.ProductoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Lógica de negocio del inventario. El controlador solo recibe/entrega HTTP. */
@Service
public class ProductoService {

    private final ProductoRepository repository;

    public ProductoService(ProductoRepository repository) {
        this.repository = repository;
    }

    public List<Producto> listar() {
        return repository.findAll(Sort.by("nombre"));
    }

    @Transactional
    public Producto crear(Producto producto) {
        String codigo = normalizar(producto.getCodigo());
        if (repository.existsByCodigo(codigo)) {
            throw new ConflictoException("Ya existe un producto con el código " + codigo);
        }
        producto.setId(null);            // el id lo genera la base de datos
        producto.setCodigo(codigo);
        return repository.save(producto);
    }

    /** Actualiza los datos del producto. La ubicación NO se toca aquí (tiene su propio endpoint). */
    @Transactional
    public Producto actualizar(Long id, Producto datos) {
        Producto existente = obtener(id);
        String codigo = normalizar(datos.getCodigo());
        if (repository.existsByCodigoAndIdNot(codigo, id)) {
            throw new ConflictoException("Ya existe un producto con el código " + codigo);
        }
        existente.setCodigo(codigo);
        existente.setNombre(datos.getNombre());
        existente.setCategoria(datos.getCategoria());
        existente.setMarca(datos.getMarca());
        existente.setCantidad(datos.getCantidad());
        existente.setStockMinimo(datos.getStockMinimo());
        existente.setProveedorId(datos.getProveedorId());
        return repository.save(existente);
    }

    @Transactional
    public void eliminar(Long id) {
        repository.delete(obtener(id));
    }

    @Transactional
    public Producto actualizarUbicacion(Long id, String zona, String estante, String repisa) {
        Producto producto = obtener(id);
        producto.setZona(zona.trim());
        producto.setEstante(estante.trim());
        producto.setRepisa(repisa.trim());
        return repository.save(producto);
    }

    /**
     * Suma (delta positivo) o resta (delta negativo) existencias.
     * Lo usa el microservicio de movimientos. Si el stock quedaría negativo -> 409.
     */
    @Transactional
    public Producto ajustarStock(String codigo, int delta) {
        String cod = normalizar(codigo);
        Producto producto = repository.findByCodigo(cod)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un producto con el código " + cod));
        int nuevo = producto.getCantidad() + delta;
        if (nuevo < 0) {
            throw new ConflictoException("Stock insuficiente: hay " + producto.getCantidad() + " unidades");
        }
        producto.setCantidad(nuevo);
        return repository.save(producto);
    }

    private Producto obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el producto con id " + id));
    }

    private String normalizar(String codigo) {
        return codigo == null ? "" : codigo.trim().toUpperCase();
    }
}
