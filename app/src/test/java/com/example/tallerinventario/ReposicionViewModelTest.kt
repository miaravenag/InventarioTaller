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
class ReposicionViewModelTest : StringSpec({

    val dispatcher = StandardTestDispatcher()

    beforeSpec {
        Dispatchers.setMain(dispatcher)
    }

    afterSpec {
        Dispatchers.resetMain()
    }

    "agrupa por proveedor solo los productos agotados o bajo el mínimo" {

        runTest(dispatcher) {

            val productosFalsos = listOf(
                Producto(1, "ACE-002", "Aceite 10W-40", "Lubricantes", cantidad = 8, stockMinimo = 10, proveedorId = 1),
                Producto(2, "ACE-001", "Aceite 5W-30", "Lubricantes", cantidad = 24, stockMinimo = 10, proveedorId = 1),
                Producto(3, "FIL-003", "Filtro de combustible", "Filtros", cantidad = 0, stockMinimo = 3, proveedorId = 2)
            )
            val proveedoresFalsos = listOf(
                Proveedor(1, "Proveedor Uno", "uno@correo.cl", "111"),
                Proveedor(2, "Proveedor Dos", "dos@correo.cl", "222")
            )

            // Repositorios simulados: ni Room ni la API externa
            val productoRepo = mockk<ProductoRepository>()
            every { productoRepo.observarProductos(any()) } returns flowOf(productosFalsos)
            val proveedorRepo = mockk<ProveedorRepository>()
            coEvery { proveedorRepo.obtenerProveedores() } returns proveedoresFalsos

            val viewModel = ReposicionViewModel(productoRepo, proveedorRepo)

            // estado usa stateIn(WhileSubscribed): hay que "suscribirse" para que se calcule
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.estado.collect { }
            }
            advanceUntilIdle()

            val grupos = viewModel.estado.value.grupos
            grupos.size shouldBe 2
            grupos[0].proveedor.nombreComercial shouldBe "Proveedor Uno"
            grupos[0].productos.map { it.codigo } shouldBe listOf("ACE-002")   // ACE-001 tiene stock de sobra
            grupos[1].productos.first().cantidadSugerida shouldBe 6            // 3 * 2 - 0
        }
    }
})
