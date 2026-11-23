package com.example.tallerinventario.data.repository

import com.example.tallerinventario.data.local.CredencialLocal
import com.example.tallerinventario.data.local.CredencialesStore
import com.example.tallerinventario.data.remote.UsuarioApiService
import com.example.tallerinventario.model.LoginRequest
import com.example.tallerinventario.model.Usuario
import retrofit2.HttpException
import java.io.IOException
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Inicio de sesión.
 *  - Con servidor: lo valida el microservicio y se guarda una credencial local (hash con sal).
 *  - Sin servidor: se valida contra la credencial local de un inicio de sesión anterior.
 */
class AuthRepository(
    private val api: UsuarioApiService,
    private val store: CredencialesStore
) {

    /** Devuelve el usuario si las credenciales son correctas, o null si son incorrectas. */
    suspend fun login(usuario: String, clave: String): Usuario? {
        val nombreUsuario = usuario.trim().lowercase()
        return try {
            val respuesta = api.login(LoginRequest(usuario.trim(), clave))
            store.guardar(crearCredencial(respuesta, clave))
            respuesta
        } catch (e: HttpException) {
            if (e.code() == 401) {
                store.eliminar(nombreUsuario)     // la clave cambió o es incorrecta: se olvida la copia local
                null
            } else {
                loginLocal(nombreUsuario, clave, e)
            }
        } catch (e: IOException) {
            loginLocal(nombreUsuario, clave, e)   // sin red o servidor apagado
        }
    }

    /** Sin conexión: valida contra la credencial guardada. Si nunca inició sesión aquí, no hay cómo validar. */
    private fun loginLocal(usuario: String, clave: String, causa: Exception): Usuario? {
        val guardada = store.obtener(usuario) ?: throw causa
        return if (hashDe(clave, guardada.sal) == guardada.hash) {
            Usuario(guardada.id, guardada.usuario, guardada.nombre, guardada.rol)
        } else {
            null
        }
    }

    private fun crearCredencial(usuario: Usuario, clave: String): CredencialLocal {
        val sal = nuevaSal()
        return CredencialLocal(usuario.id, usuario.usuario, usuario.nombre, usuario.rol, sal, hashDe(clave, sal))
    }

    private fun hashDe(clave: String, sal: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest((sal + clave).toByteArray())
            .joinToString("") { "%02x".format(it) }

    private fun nuevaSal(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
