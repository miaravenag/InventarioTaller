package com.example.tallerinventario.data.remote

import retrofit2.http.GET

data class CompanyDto(val name: String)

/** Un "usuario" de la API de prueba se usa como proveedor ficticio. */
data class ProveedorDto(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String,
    val company: CompanyDto?
)

// API EXTERNA (no es nuestra): https://jsonplaceholder.typicode.com/users
interface ProveedorApiService {

    @GET("users")
    suspend fun obtenerProveedores(): List<ProveedorDto>
}
