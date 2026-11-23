package com.example.tallerinventario.data.remote

import com.example.tallerinventario.model.CrearUsuarioRequest
import com.example.tallerinventario.model.EditarUsuarioRequest
import com.example.tallerinventario.model.LoginRequest
import com.example.tallerinventario.model.Usuario
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Endpoints de NUESTRO microservicio usuarios-service (puerto 8083)
interface UsuarioApiService {

    @POST("api/usuarios/login")
    suspend fun login(@Body request: LoginRequest): Usuario

    @GET("api/usuarios")
    suspend fun obtenerUsuarios(): List<Usuario>

    @POST("api/usuarios")
    suspend fun crearUsuario(@Body request: CrearUsuarioRequest): Usuario

    @PUT("api/usuarios/{id}")
    suspend fun editarUsuario(@Path("id") id: Long, @Body request: EditarUsuarioRequest): Usuario

    @DELETE("api/usuarios/{id}")
    suspend fun eliminarUsuario(@Path("id") id: Long)
}
