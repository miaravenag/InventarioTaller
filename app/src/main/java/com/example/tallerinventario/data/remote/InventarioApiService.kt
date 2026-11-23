package com.example.tallerinventario.data.remote

import com.example.tallerinventario.model.Producto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

data class UbicacionRequest(val zona: String, val estante: String, val repisa: String)

// Endpoints de NUESTRO microservicio inventario-service (puerto 8081)
interface InventarioApiService {

    @GET("api/productos")
    suspend fun obtenerProductos(): List<Producto>

    @POST("api/productos")
    suspend fun crearProducto(@Body producto: Producto): Producto

    @PUT("api/productos/{id}")
    suspend fun actualizarProducto(@Path("id") id: Long, @Body producto: Producto): Producto

    @DELETE("api/productos/{id}")
    suspend fun eliminarProducto(@Path("id") id: Long)

    @PUT("api/productos/{id}/ubicacion")
    suspend fun actualizarUbicacion(@Path("id") id: Long, @Body ubicacion: UbicacionRequest): Producto
}
