package com.example.tallerinventario.data.repository

import com.example.tallerinventario.data.remote.MovimientoApiService
import com.example.tallerinventario.model.Movimiento
import com.example.tallerinventario.model.MovimientoRequest

/** Acceso a los movimientos (microservicio movimientos-service). */
class MovimientoRepository(private val api: MovimientoApiService) {

    suspend fun registrar(request: MovimientoRequest): Movimiento = api.registrarMovimiento(request)

    suspend fun obtenerHistorial(): List<Movimiento> = api.obtenerHistorial()
}
