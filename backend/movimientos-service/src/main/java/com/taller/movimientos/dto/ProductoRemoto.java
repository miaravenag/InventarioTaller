package com.taller.movimientos.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Datos del producto que devuelve el microservicio de inventario (solo los que se necesitan). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductoRemoto(String codigo, String nombre, int cantidad) {
}
