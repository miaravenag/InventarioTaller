package com.example.tallerinventario.data.remote

import com.example.tallerinventario.model.Movimiento
import com.example.tallerinventario.model.MovimientoRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

// Endpoints de NUESTRO microservicio movimientos-service (puerto 8082)
interface MovimientoApiService {

    @POST("api/movimientos")
    suspend fun registrarMovimiento(@Body request: MovimientoRequest): Movimiento

    @GET("api/movimientos")
    suspend fun obtenerHistorial(): List<Movimiento>
}
