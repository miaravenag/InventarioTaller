package com.taller.inventario.controller;

import com.taller.inventario.model.Producto;
import com.taller.inventario.model.UbicacionRequest;
import com.taller.inventario.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService service;

    public ProductoController(ProductoService service) {
        this.service = service;
    }

    // GET /api/productos  -> lista todos (la app lo usa para sincronizar)
    @GetMapping
    public List<Producto> listar() {
        return service.listar();
    }

    // POST /api/productos  -> crea un producto
    @PostMapping
    public ResponseEntity<Producto> crear(@Valid @RequestBody Producto producto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(producto));
    }

    // PUT /api/productos/{id}  -> edita los datos del producto
    @PutMapping("/{id}")
    public Producto actualizar(@PathVariable Long id, @Valid @RequestBody Producto producto) {
        return service.actualizar(id, producto);
    }

    // DELETE /api/productos/{id}  -> elimina
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // PUT /api/productos/{id}/ubicacion  -> cambia zona, estante y repisa
    @PutMapping("/{id}/ubicacion")
    public Producto actualizarUbicacion(@PathVariable Long id, @Valid @RequestBody UbicacionRequest ubicacion) {
        return service.actualizarUbicacion(id, ubicacion.zona(), ubicacion.estante(), ubicacion.repisa());
    }

    // PATCH /api/productos/codigo/{codigo}/stock?delta=-3  -> lo llama el microservicio de movimientos
    @PatchMapping("/codigo/{codigo}/stock")
    public Producto ajustarStock(@PathVariable String codigo, @RequestParam int delta) {
        return service.ajustarStock(codigo, delta);
    }
}
