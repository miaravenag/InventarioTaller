package com.taller.movimientos.controller;

import com.taller.movimientos.dto.MovimientoRequest;
import com.taller.movimientos.model.Movimiento;
import com.taller.movimientos.service.MovimientoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/movimientos")
public class MovimientoController {

    private final MovimientoService service;

    public MovimientoController(MovimientoService service) {
        this.service = service;
    }

    // POST /api/movimientos  -> registra un movimiento y actualiza el stock
    @PostMapping
    public ResponseEntity<Movimiento> registrar(@Valid @RequestBody MovimientoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrar(request));
    }

    // GET /api/movimientos  -> historial (los 50 más recientes)
    @GetMapping
    public List<Movimiento> historial() {
        return service.historial();
    }
}
