package com.example.tallerinventario.data.local

import android.content.Context
import com.example.tallerinventario.model.Rol
import com.google.gson.Gson

/**
 * Credencial guardada en el dispositivo tras un inicio de sesión exitoso.
 * Nunca se guarda la clave: solo su hash con una "sal" aleatoria.
 */
data class CredencialLocal(
    val id: Long,
    val usuario: String,
    val nombre: String,
    val rol: Rol,
    val sal: String,
    val hash: String
)

/** Almacén de credenciales locales (interfaz para poder simularlo en las pruebas). */
interface CredencialesStore {
    fun obtener(usuario: String): CredencialLocal?
    fun guardar(credencial: CredencialLocal)
    fun eliminar(usuario: String)
}

/** Implementación real: SharedPreferences privadas de la app. */
class CredencialesPreferences(context: Context) : CredencialesStore {

    private val prefs =
        context.applicationContext.getSharedPreferences("credenciales_locales", Context.MODE_PRIVATE)
    private val gson = Gson()

    override fun obtener(usuario: String): CredencialLocal? =
        prefs.getString(usuario, null)?.let {
            runCatching { gson.fromJson(it, CredencialLocal::class.java) }.getOrNull()
        }

    override fun guardar(credencial: CredencialLocal) {
        prefs.edit().putString(credencial.usuario, gson.toJson(credencial)).apply()
    }

    override fun eliminar(usuario: String) {
        prefs.edit().remove(usuario).apply()
    }
}
