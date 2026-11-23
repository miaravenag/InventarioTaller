package com.example.tallerinventario

import com.example.tallerinventario.data.local.DatosEjemplo
import com.example.tallerinventario.data.local.ProductoDao
import com.example.tallerinventario.data.local.ProductoEntity
import com.example.tallerinventario.data.local.toEntity
import com.example.tallerinventario.data.local.toModel
import com.example.tallerinventario.data.remote.InventarioApiService
import com.example.tallerinventario.data.remote.UbicacionRequest
import com.example.tallerinventario.data.repository.ProductoRepository
import com.example.tallerinventario.model.Producto

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf

// Repositorio con DAO (Room) y API (Retrofit) simulados: se prueba la lógica, no la red ni la BD
class ProductoRepositoryTest : StringSpec({

    val aceite = Producto(1, "ACE-001", "Aceite", "Lubricantes", cantidad = 24, stockMinimo = 10)
    val filtro = Producto(2, "FIL-001", "Filtro", "Filtros", cantidad = 4, stockMinimo = 6)

    "sin texto de búsqueda lee todos los productos de Room y los convierte al modelo" {
        val dao = mockk<ProductoDao>()
        every { dao.observarTodos() } returns flowOf(listOf(aceite.toEntity()))
        val repo = ProductoRepository(dao, mockk())

        repo.observarProductos("").first() shouldBe listOf(aceite)
    }

    "con texto de búsqueda consulta el DAO con el texto sin espacios" {
        val dao = mockk<ProductoDao>()
        every { dao.buscar("ace") } returns flowOf(listOf(aceite.toEntity()))
        val repo = ProductoRepository(dao, mockk())

        repo.observarProductos("  ace ").first() shouldBe listOf(aceite)
    }

    "sincronizar pide los productos al microservicio, los guarda en Room y borra los que ya no existen" {
        val dao = mockk<ProductoDao>()
        val api = mockk<InventarioApiService>()
        coEvery { api.obtenerProductos() } returns listOf(aceite, filtro)
        coEvery { dao.insertarTodos(any()) } just Runs
        coEvery { dao.eliminarFueraDe(any()) } just Runs

        ProductoRepository(dao, api).sincronizar()

        coVerify(exactly = 1) { dao.insertarTodos(listOf(aceite.toEntity(), filtro.toEntity())) }
        coVerify(exactly = 1) { dao.eliminarFueraDe(listOf(1L, 2L)) }
    }

    "guardar un producto nuevo (id 0) hace POST y luego sincroniza" {
        val dao = mockk<ProductoDao>()
        val api = mockk<InventarioApiService>()
        val nuevo = aceite.copy(id = 0)
        coEvery { api.crearProducto(any()) } returns aceite
        coEvery { api.obtenerProductos() } returns listOf(aceite)
        coEvery { dao.insertarTodos(any()) } just Runs
        coEvery { dao.eliminarFueraDe(any()) } just Runs

        ProductoRepository(dao, api).guardar(nuevo)

        coVerify(exactly = 1) { api.crearProducto(nuevo) }
        coVerify(exactly = 0) { api.actualizarProducto(any(), any()) }
        coVerify(exactly = 1) { api.obtenerProductos() }
    }

    "guardar un producto existente hace PUT con su id" {
        val dao = mockk<ProductoDao>()
        val api = mockk<InventarioApiService>()
        coEvery { api.actualizarProducto(any(), any()) } returns aceite
        coEvery { api.obtenerProductos() } returns listOf(aceite)
        coEvery { dao.insertarTodos(any()) } just Runs
        coEvery { dao.eliminarFueraDe(any()) } just Runs

        ProductoRepository(dao, api).guardar(aceite)

        coVerify(exactly = 1) { api.actualizarProducto(1L, aceite) }
        coVerify(exactly = 0) { api.crearProducto(any()) }
    }

    "eliminar borra el producto en el microservicio y en la copia local" {
        val dao = mockk<ProductoDao>()
        val api = mockk<InventarioApiService>()
        coEvery { api.eliminarProducto(any()) } just Runs
        coEvery { dao.eliminarPorId(any()) } just Runs

        ProductoRepository(dao, api).eliminar(5L)

        coVerify(exactly = 1) { api.eliminarProducto(5L) }
        coVerify(exactly = 1) { dao.eliminarPorId(5L) }
    }

    "actualizar la ubicación envía zona, estante y repisa sin espacios y sincroniza" {
        val dao = mockk<ProductoDao>()
        val api = mockk<InventarioApiService>()
        coEvery { api.actualizarUbicacion(any(), any()) } returns aceite
        coEvery { api.obtenerProductos() } returns listOf(aceite)
        coEvery { dao.insertarTodos(any()) } just Runs
        coEvery { dao.eliminarFueraDe(any()) } just Runs

        ProductoRepository(dao, api).actualizarUbicacion(1L, " A ", "2", " 3")

        coVerify(exactly = 1) { api.actualizarUbicacion(1L, UbicacionRequest("A", "2", "3")) }
        coVerify(exactly = 1) { api.obtenerProductos() }
    }

    "cargarEjemplos ignora los productos que ya existen (409) y no falla" {
        val dao = mockk<ProductoDao>()
        val api = mockk<InventarioApiService>()
        coEvery { api.crearProducto(any()) } throws crearErrorHttp(409)
        coEvery { api.obtenerProductos() } returns emptyList()
        coEvery { dao.insertarTodos(any()) } just Runs
        coEvery { dao.eliminarFueraDe(any()) } just Runs

        ProductoRepository(dao, api).cargarEjemplos()

        coVerify(exactly = DatosEjemplo.productos.size) { api.crearProducto(any()) }
        coVerify(exactly = 1) { api.obtenerProductos() }
    }

    "existeCodigo es true solo si el código pertenece a OTRO producto" {
        val dao = mockk<ProductoDao>()
        val entidad: ProductoEntity = aceite.toEntity()
        coEvery { dao.obtenerPorCodigo("ACE-001") } returns entidad
        coEvery { dao.obtenerPorCodigo("NUEVO-1") } returns null
        val repo = ProductoRepository(dao, mockk())

        repo.existeCodigo("ACE-001", 0L) shouldBe true     // producto nuevo con código repetido
        repo.existeCodigo("ACE-001", 1L) shouldBe false    // editando el mismo producto
        repo.existeCodigo("NUEVO-1", 0L) shouldBe false    // código libre
    }

    "obtenerPorId y obtenerPorCodigo devuelven el modelo (o null si no existe)" {
        val dao = mockk<ProductoDao>()
        coEvery { dao.obtenerPorId(1L) } returns aceite.toEntity()
        coEvery { dao.obtenerPorId(99L) } returns null
        coEvery { dao.obtenerPorCodigo("ACE-001") } returns aceite.toEntity()
        val repo = ProductoRepository(dao, mockk())

        repo.obtenerPorId(1L) shouldBe aceite
        repo.obtenerPorId(99L) shouldBe null
        repo.obtenerPorCodigo("ACE-001") shouldBe aceite
    }

    "el mapper entre Room y el modelo no pierde datos" {
        val completo = Producto(3, "X-1", "Nombre", "Cat", 5, 2, "Marca", 4, "A", "1", "2")
        completo.toEntity().toModel() shouldBe completo
    }
})
