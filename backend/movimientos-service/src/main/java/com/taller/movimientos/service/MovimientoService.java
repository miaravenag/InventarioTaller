package com.taller.movimientos.service;

import com.taller.movimientos.client.InventarioClient;
import com.taller.movimientos.dto.MovimientoRequest;
import com.taller.movimientos.dto.ProductoRemoto;
import com.taller.movimientos.model.Movimiento;
import com.taller.movimientos.repository.MovimientoRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MovimientoService {

    private final MovimientoRepository repository;
    private final InventarioClient inventarioClient;

    public MovimientoService(MovimientoRepository repository, InventarioClient inventarioClient) {
        this.repository = repository;
        this.inventarioClient = inventarioClient;
    }

    /**
     * 1) Calcula el efecto sobre el stock según el tipo (+ ingreso/devolución, - venta/consumo/ajuste).
     * 2) Pide al inventario aplicar el cambio (si no hay stock suficiente, el inventario responde 409).
     * 3) Solo si el stock se actualizó, guarda el movimiento en el historial.
     */
    public Movimiento registrar(MovimientoRequest request) {
        int delta = request.tipo().getFactor() * request.cantidad();
        ProductoRemoto producto = inventarioClient.ajustarStock(request.codigoProducto().trim(), delta);

        Movimiento movimiento = new Movimiento();
        movimiento.setCodigoProducto(producto.codigo());
        movimiento.setNombreProducto(producto.nombre());
        movimiento.setTipo(request.tipo());
        movimiento.setCantidad(request.cantidad());
        movimiento.setStockResultante(producto.cantidad());
        movimiento.setNota(request.nota());
        movimiento.setFecha(LocalDateTime.now());
        return repository.save(movimiento);
    }

    public List<Movimiento> historial() {
        return repository.findTop50ByOrderByFechaDescIdDesc();
    }
}
