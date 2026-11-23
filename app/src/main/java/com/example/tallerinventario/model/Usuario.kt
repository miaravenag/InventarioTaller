package com.example.tallerinventario.model

/** Los nombres (ADMIN, USUARIO) coinciden con el enum Rol del microservicio. */
enum class Rol(val etiqueta: String) {
    ADMIN("Administrador"),
    USUARIO("Usuario")
}

/** Usuario que devuelve el microservicio (nunca incluye la clave). */
data class Usuario(
    val id: Long,
    val usuario: String,
    val nombre: String,
    val rol: Rol
)

data class LoginRequest(val usuario: String, val clave: String)

data class CrearUsuarioRequest(
    val usuario: String,
    val nombre: String,
    val clave: String,
    val rol: Rol
)

/** clave = null significa "no cambiar la clave". */
data class EditarUsuarioRequest(
    val nombre: String,
    val rol: Rol,
    val clave: String?
)
