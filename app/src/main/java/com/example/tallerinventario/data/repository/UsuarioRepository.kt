package com.example.tallerinventario.data.repository

import com.example.tallerinventario.data.remote.UsuarioApiService
import com.example.tallerinventario.model.CrearUsuarioRequest
import com.example.tallerinventario.model.EditarUsuarioRequest
import com.example.tallerinventario.model.Usuario

/** CRUD de usuarios (microservicio usuarios-service). */
class UsuarioRepository(private val api: UsuarioApiService) {

    suspend fun listar(): List<Usuario> = api.obtenerUsuarios()

    suspend fun crear(request: CrearUsuarioRequest): Usuario = api.crearUsuario(request)

    suspend fun editar(id: Long, request: EditarUsuarioRequest): Usuario = api.editarUsuario(id, request)

    suspend fun eliminar(id: Long) = api.eliminarUsuario(id)
}
