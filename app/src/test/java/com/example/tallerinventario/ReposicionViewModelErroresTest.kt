package com.example.tallerinventario

import com.example.tallerinventario.data.repository.ProductoRepository
import com.example.tallerinventario.data.repository.ProveedorRepository
import com.example.tallerinventario.model.Producto
import com.example.tallerinventario.model.Proveedor
import com.example.tallerinventario.ui.reposicion.ReposicionViewModel

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class ReposicionViewModelErroresTest : StringSpec({

    val dispatcher = StandardTestDispatcher()

    beforeSpec { Dispatchers.setMain(dispatcher) }
    afterSpec { Dispatchers.resetMain() }

    val bajoMinimo = Producto(1, "ACE-002", "Aceite 10W-40", "Lubricantes", cantidad = 8, stockMinimo = 10, proveedorId = 1)
    val conStock = Producto(2, "ACE-001", "Aceite 5W-30", "Lubricantes", cantidad = 24, stockMinimo = 10, proveedorId = 1)

    "si la API externa falla, muestra el error y usa un proveedor genérico sin correo" {
        runTest(dispatcher) {
            val productoRepo = mockk<ProductoRepository>()
            every { productoRepo.observarProductos(any()) } returns flowOf(listOf(bajoMinimo))
            val proveedorRepo = mockk<ProveedorRepository>()
            coEvery { proveedorRepo.obtenerProveedores() } throws RuntimeException("sin red")

            val viewModel = ReposicionViewModel(productoRepo, proveedorRepo)
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.estado.collect { } }
            advanceUntilIdle()

            val estado = viewModel.estado.value
            estado.error shouldBe "No se pudo consultar la API de proveedores."
            estado.cargando shouldBe false
            estado.grupos.single().proveedor.nombreComercial shouldBe "Proveedor #1"
            estado.grupos.single().proveedor.correo shouldBe ""
        }
    }

    "si ningún producto está bajo el mínimo no hay grupos de reposición" {
        runTest(dispatcher) {
            val productoRepo = mockk<ProductoRepository>()
            every { productoRepo.observarProductos(any()) } returns flowOf(listOf(conStock))
            val proveedorRepo = mockk<ProveedorRepository>()
            coEvery { proveedorRepo.obtenerProveedores() } returns listOf(Proveedor(1, "Uno", "uno@mail.cl", "1"))

            val viewModel = ReposicionViewModel(productoRepo, proveedorRepo)
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.estado.collect { } }
            advanceUntilIdle()

            viewModel.estado.value.grupos shouldBe emptyList()
            viewModel.estado.value.cargando shouldBe false
        }
    }

    "al reintentar y responder la API, desaparece el error" {
        runTest(dispatcher) {
            val productoRepo = mockk<ProductoRepository>()
            every { productoRepo.observarProductos(any()) } returns flowOf(listOf(bajoMinimo))
            val proveedorRepo = mockk<ProveedorRepository>()
            coEvery { proveedorRepo.obtenerProveedores() } throws RuntimeException("sin red")

            val viewModel = ReposicionViewModel(productoRepo, proveedorRepo)
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.estado.collect { } }
            advanceUntilIdle()

            coEvery { proveedorRepo.obtenerProveedores() } returns listOf(Proveedor(1, "Proveedor Uno", "uno@mail.cl", "1"))
            viewModel.cargarProveedores()
            advanceUntilIdle()

            viewModel.estado.value.error shouldBe null
            viewModel.estado.value.grupos.single().proveedor.nombreComercial shouldBe "Proveedor Uno"
        }
    }
})
