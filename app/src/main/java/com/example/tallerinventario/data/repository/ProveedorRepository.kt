package com.example.tallerinventario.data.repository

import com.example.tallerinventario.data.remote.ProveedorApiService
import com.example.tallerinventario.model.Proveedor

/** Consulta la API EXTERNA de proveedores ficticios y la convierte a nuestro modelo. */
class ProveedorRepository(private val api: ProveedorApiService) {

    suspend fun obtenerProveedores(): List<Proveedor> =
        api.obtenerProveedores().map {
            Proveedor(
                id = it.id,
                nombreComercial = it.company?.name ?: it.name,
                correo = it.email,
                telefono = it.phone
            )
        }
}
