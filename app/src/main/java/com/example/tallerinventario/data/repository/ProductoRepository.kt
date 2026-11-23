package com.example.tallerinventario.data.repository

import com.example.tallerinventario.data.local.DatosEjemplo
import com.example.tallerinventario.data.local.ProductoDao
import com.example.tallerinventario.data.local.toEntity
import com.example.tallerinventario.data.local.toModel
import com.example.tallerinventario.data.remote.InventarioApiService
import com.example.tallerinventario.data.remote.UbicacionRequest
import com.example.tallerinventario.model.Producto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException

/**
 * Única puerta de acceso a los datos de productos.
 *  - Los datos "reales" viven en el microservicio (persistencia remota).
 *  - Room es una copia local: la UI siempre lee de Room, y Room se actualiza con sincronizar().
 */
class ProductoRepository(
    private val dao: ProductoDao,
    private val api: InventarioApiService
) {

    fun observarProductos(texto: String): Flow<List<Producto>> {
        val origen = if (texto.isBlank()) dao.observarTodos() else dao.buscar(texto.trim())
        return origen.map { lista -> lista.map { it.toModel() } }
    }

    suspend fun obtenerPorId(id: Long): Producto? = dao.obtenerPorId(id)?.toModel()

    suspend fun obtenerPorCodigo(codigo: String): Producto? = dao.obtenerPorCodigo(codigo)?.toModel()

    /** true si ya existe OTRO producto (distinto a idActual) con ese código. */
    suspend fun existeCodigo(codigo: String, idActual: Long): Boolean {
        val existente = dao.obtenerPorCodigo(codigo)
        return existente != null && existente.id != idActual
    }

    /** GET al microservicio y actualiza la copia local. */
    suspend fun sincronizar() {
        val remotos = api.obtenerProductos()
        dao.insertarTodos(remotos.map { it.toEntity() })
        dao.eliminarFueraDe(remotos.map { it.id })
    }

    /** POST si es nuevo (id = 0) o PUT si ya existe; luego sincroniza. */
    suspend fun guardar(producto: Producto) {
        if (producto.id == 0L) api.crearProducto(producto)
        else api.actualizarProducto(producto.id, producto)
        sincronizar()
    }

    suspend fun eliminar(id: Long) {
        api.eliminarProducto(id)
        dao.eliminarPorId(id)
    }

    suspend fun actualizarUbicacion(id: Long, zona: String, estante: String, repisa: String) {
        api.actualizarUbicacion(id, UbicacionRequest(zona.trim(), estante.trim(), repisa.trim()))
        sincronizar()
    }

    /** Envía los productos ficticios al microservicio (si el código ya existe, el servidor responde 409 y se ignora). */
    suspend fun cargarEjemplos() {
        DatosEjemplo.productos.forEach { ejemplo ->
            try {
                api.crearProducto(ejemplo.toModel())
            } catch (e: HttpException) {
                // ya existía: se ignora
            }
        }
        sincronizar()
    }
}
