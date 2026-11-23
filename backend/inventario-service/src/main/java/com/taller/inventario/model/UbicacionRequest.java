package com.taller.inventario.model;

import jakarta.validation.constraints.NotBlank;

/** Cuerpo de la petición para cambiar la ubicación de un producto. */
public record UbicacionRequest(
        @NotBlank(message = "La zona es obligatoria") String zona,
        @NotBlank(message = "El estante es obligatorio") String estante,
        @NotBlank(message = "La repisa es obligatoria") String repisa
) {
}
