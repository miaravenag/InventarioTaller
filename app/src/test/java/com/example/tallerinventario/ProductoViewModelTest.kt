package com.example.tallerinventario

import com.example.tallerinventario.data.repository.ProductoRepository
import com.example.tallerinventario.ui.producto.ProductoViewModel

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class ProductoViewModelTest : StringSpec({

    val dispatcher = StandardTestDispatcher()

    beforeSpec {
        Dispatchers.setMain(dispatcher)
    }

    afterSpec {
        Dispatchers.resetMain()
    }

    // Repositorio simulado: no usa Room ni el microservicio
    fun repositorioFalso(): ProductoRepository {
        val repo = mockk<ProductoRepository>()
        every { repo.observarProductos(any()) } returns flowOf(emptyList())
        coEvery { repo.sincronizar() } just Runs
        return repo
    }

    "guardar con el formulario vacío muestra errores y NO llama al repositorio" {

        runTest(dispatcher) {

            val repo = repositorioFalso()
            val viewModel = ProductoViewModel(repo)
            advanceUntilIdle()

            viewModel.guardar()
            advanceUntilIdle()

            viewModel.formState.value.codigoError shouldBe "El código es obligatorio"
            viewModel.formState.value.nombreError shouldBe "El nombre es obligatorio"
            viewModel.formState.value.guardadoExitosamente shouldBe false
            coVerify(exactly = 0) { repo.guardar(any()) }
        }
    }

    "guardar con datos válidos llama al repositorio y marca guardadoExitosamente" {

        runTest(dispatcher) {

            val repo = repositorioFalso()
            coEvery { repo.existeCodigo(any(), any()) } returns false
            coEvery { repo.guardar(any()) } just Runs

            val viewModel = ProductoViewModel(repo)
            advanceUntilIdle()

            viewModel.onCodigoChange("ACE-009")
            viewModel.onNombreChange("Aceite de prueba")
            viewModel.onCategoriaChange("Lubricantes")
            viewModel.onMarcaChange("Mobil")
            viewModel.onCantidadChange("10")
            viewModel.onStockMinimoChange("4")
            viewModel.onProveedorChange("1")

            viewModel.guardar()
            advanceUntilIdle()

            coVerify(exactly = 1) { repo.guardar(any()) }
            viewModel.formState.value.guardadoExitosamente shouldBe true
        }
    }

    "si el servidor falla, la app muestra un error y no se cierra" {

        runTest(dispatcher) {

            val repo = repositorioFalso()
            coEvery { repo.existeCodigo(any(), any()) } returns false
            coEvery { repo.guardar(any()) } throws RuntimeException("sin conexión")

            val viewModel = ProductoViewModel(repo)
            advanceUntilIdle()

            viewModel.onCodigoChange("ACE-009")
            viewModel.onNombreChange("Aceite de prueba")
            viewModel.onCategoriaChange("Lubricantes")
            viewModel.onMarcaChange("Mobil")
            viewModel.onCantidadChange("10")
            viewModel.onStockMinimoChange("4")
            viewModel.onProveedorChange("1")

            viewModel.guardar()
            advanceUntilIdle()

            viewModel.formState.value.errorGeneral shouldBe "No se pudo guardar el producto. Intenta nuevamente."
            viewModel.formState.value.guardadoExitosamente shouldBe false
        }
    }
})
