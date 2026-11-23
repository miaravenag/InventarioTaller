package com.taller.movimientos.repository;

import com.taller.movimientos.model.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    // Los 50 movimientos más recientes
    List<Movimiento> findTop50ByOrderByFechaDescIdDesc();
}
