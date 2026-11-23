package com.example.tallerinventario

import com.example.tallerinventario.data.repository.MovimientoRepository
import com.example.tallerinventario.data.repository.ProductoRepository
import com.example.tallerinventario.model.TipoMovimiento
import com.example.tallerinventario.ui.movimiento.MovimientoViewModel

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

import io.mockk.coEvery
import io.mockk.mockk

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class MovimientoViewModelErroresTest : StringSpec({

    val dispatcher = StandardTestDispatcher()

    beforeSpec { Dispatchers.setMain(dispatcher) }
    afterSpec { Dispatchers.resetMain() }

    // ViewModel cuyo microservicio responde con el error indicado al registrar
    fun viewModelQueFalla(error: Throwable): MovimientoViewModel {
        val movimientos = mockk<MovimientoRepository>()
        coEvery { movimientos.obtenerHistorial() } returns emptyList()
        coEvery { movimientos.registrar(any()) } throws error
        return MovimientoViewModel(movimientos, mockk<ProductoRepository>())
    }

    fun MovimientoViewModel.intentarVenta() {
        onCodigoChange("ACE-001")
        onTipoChange(TipoMovimiento.VENTA)
        onCantidadChange("2")
        registrar()
    }

    "404 del servidor: el código no existe" {
        runTest(dispatcher) {
            val viewModel = viewModelQueFalla(crearErrorHttp(404))
            advanceUntilIdle()

            viewModel.intentarVenta()
            advanceUntilIdle()

            viewModel.estado.value.codigoError shouldBe "No existe un producto con ese código"
            viewModel.estado.value.guardando shouldBe false
        }
    }

    "409 del servidor: stock insuficiente" {
        runTest(dispatcher) {
            val viewModel = viewModelQueFalla(crearErrorHttp(409))
            advanceUntilIdle()

            viewModel.intentarVenta()
            advanceUntilIdle()

            viewModel.estado.value.errorGeneral shouldBe "Stock insuficiente para este movimiento"
            viewModel.estado.value.guardando shouldBe false
        }
    }

    "otro error HTTP muestra el código de la respuesta" {
        runTest(dispatcher) {
            val viewModel = viewModelQueFalla(crearErrorHttp(500))
            advanceUntilIdle()

            viewModel.intentarVenta()
            advanceUntilIdle()

            viewModel.estado.value.errorGeneral shouldBe "Error del servidor (500)"
        }
    }

    "sin conexión al servidor muestra el mensaje de conexión" {
        runTest(dispatcher) {
            val viewModel = viewModelQueFalla(RuntimeException("sin red"))
            advanceUntilIdle()

            viewModel.intentarVenta()
            advanceUntilIdle()

            viewModel.estado.value.errorGeneral shouldBe "No se pudo conectar con el servidor."
            viewModel.estado.value.guardando shouldBe false
        }
    }

    "validaciones: código vacío, cantidad vacía y cantidad con letras" {
        runTest(dispatcher) {
            val viewModel = viewModelQueFalla(RuntimeException())
            advanceUntilIdle()

            viewModel.registrar()
            viewModel.estado.value.codigoError shouldBe "Ingresa el código del producto"
            viewModel.estado.value.cantidadError shouldBe "La cantidad es obligatoria"

            viewModel.onCantidadChange("abc")
            viewModel.registrar()
            viewModel.estado.value.cantidadError shouldBe "La cantidad debe ser un número entero"
        }
    }

    "cambiar el tipo y la nota actualiza el formulario" {
        runTest(dispatcher) {
            val viewModel = viewModelQueFalla(RuntimeException())
            advanceUntilIdle()

            viewModel.onTipoChange(TipoMovimiento.CONSUMO)
            viewModel.onNotaChange("Cambio de aceite")

            viewModel.estado.value.tipo shouldBe TipoMovimiento.CONSUMO
            viewModel.estado.value.nota shouldBe "Cambio de aceite"
        }
    }

    "si el historial no se puede cargar, muestra el mensaje de conexión" {
        runTest(dispatcher) {
            val movimientos = mockk<MovimientoRepository>()
            coEvery { movimientos.obtenerHistorial() } throws RuntimeException("sin red")
            val viewModel = MovimientoViewModel(movimientos, mockk<ProductoRepository>())
            advanceUntilIdle()

            viewModel.estado.value.errorGeneral shouldBe "No se pudo conectar con el servidor."
        }
    }
})
