package com.taller.movimientos.dto;

import com.taller.movimientos.model.TipoMovimiento;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Cuerpo del POST /api/movimientos (lo que envía la app). */
public record MovimientoRequest(
        @NotBlank(message = "El código del producto es obligatorio") String codigoProducto,
        @NotNull(message = "El tipo de movimiento es obligatorio") TipoMovimiento tipo,
        @Min(value = 1, message = "La cantidad debe ser mayor a cero") int cantidad,
        String nota
) {
}
