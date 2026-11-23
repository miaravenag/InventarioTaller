package com.example.tallerinventario

import com.example.tallerinventario.data.repository.MovimientoRepository
import com.example.tallerinventario.data.repository.ProductoRepository
import com.example.tallerinventario.model.Movimiento
import com.example.tallerinventario.model.MovimientoRequest
import com.example.tallerinventario.model.TipoMovimiento
import com.example.tallerinventario.ui.movimiento.MovimientoViewModel

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class MovimientoViewModelTest : StringSpec({

    val dispatcher = StandardTestDispatcher()

    beforeSpec {
        Dispatchers.setMain(dispatcher)
    }

    afterSpec {
        Dispatchers.resetMain()
    }

    "una cantidad inválida muestra error y NO llama al microservicio" {

        runTest(dispatcher) {

            val movimientos = mockk<MovimientoRepository>()
            coEvery { movimientos.obtenerHistorial() } returns emptyList()
            val productos = mockk<ProductoRepository>()

            val viewModel = MovimientoViewModel(movimientos, productos)
            advanceUntilIdle()

            viewModel.onCodigoChange("ACE-001")
            viewModel.onCantidadChange("0")
            viewModel.registrar()
            advanceUntilIdle()

            viewModel.estado.value.cantidadError shouldBe "La cantidad debe ser mayor a cero"
            coVerify(exactly = 0) { movimientos.registrar(any()) }
        }
    }

    "un movimiento válido se envía al microservicio y se limpia el formulario" {

        runTest(dispatcher) {

            val respuesta = Movimiento(
                id = 1, codigoProducto = "ACE-001", nombreProducto = "Aceite motor 5W-30 1L",
                tipo = TipoMovimiento.VENTA, cantidad = 2, stockResultante = 22,
                nota = null, fecha = "2026-11-21T10:00:00"
            )

            val movimientos = mockk<MovimientoRepository>()
            coEvery { movimientos.obtenerHistorial() } returns emptyList()
            coEvery { movimientos.registrar(any()) } returns respuesta

            val productos = mockk<ProductoRepository>()
            coEvery { productos.sincronizar() } just Runs

            val viewModel = MovimientoViewModel(movimientos, productos)
            advanceUntilIdle()

            viewModel.onCodigoChange("ace-001")          // se normaliza a mayúsculas
            viewModel.onTipoChange(TipoMovimiento.VENTA)
            viewModel.onCantidadChange("2")
            viewModel.registrar()
            advanceUntilIdle()

            coVerify(exactly = 1) {
                movimientos.registrar(MovimientoRequest("ACE-001", TipoMovimiento.VENTA, 2, ""))
            }
            viewModel.estado.value.codigo shouldBe ""
            viewModel.estado.value.mensaje!! shouldContain "22"
        }
    }
})
