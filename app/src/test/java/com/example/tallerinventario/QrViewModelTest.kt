package com.example.tallerinventario

import com.example.tallerinventario.data.repository.ProductoRepository
import com.example.tallerinventario.model.Producto
import com.example.tallerinventario.ui.qr.QrViewModel

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class QrViewModelTest : StringSpec({

    val dispatcher = StandardTestDispatcher()

    beforeSpec { Dispatchers.setMain(dispatcher) }
    afterSpec { Dispatchers.resetMain() }

    val aceite = Producto(1, "ACE-001", "Aceite", "Lubricantes", cantidad = 24, stockMinimo = 10)

    "un QR de un producto registrado busca el código normalizado y entrega el producto" {
        runTest(dispatcher) {
            val repo = mockk<ProductoRepository>()
            coEvery { repo.obtenerPorCodigo("ACE-001") } returns aceite
            val viewModel = QrViewModel(repo)

            viewModel.onQrDetectado("  ace-001 ")
            advanceUntilIdle()

            viewModel.estado.value.codigoLeido shouldBe "ACE-001"
            viewModel.estado.value.producto shouldBe aceite
            viewModel.estado.value.buscando shouldBe false
            viewModel.estado.value.escaneando shouldBe false
        }
    }

    "un QR de un código no registrado deja el producto en null" {
        runTest(dispatcher) {
            val repo = mockk<ProductoRepository>()
            coEvery { repo.obtenerPorCodigo(any()) } returns null
            val viewModel = QrViewModel(repo)

            viewModel.onQrDetectado("XXX-999")
            advanceUntilIdle()

            viewModel.estado.value.codigoLeido shouldBe "XXX-999"
            viewModel.estado.value.producto shouldBe null
        }
    }

    "mientras no se reinicia, un segundo QR se ignora" {
        runTest(dispatcher) {
            val repo = mockk<ProductoRepository>()
            coEvery { repo.obtenerPorCodigo(any()) } returns aceite
            val viewModel = QrViewModel(repo)

            viewModel.onQrDetectado("ACE-001")
            viewModel.onQrDetectado("OTRO-1")
            advanceUntilIdle()

            coVerify(exactly = 1) { repo.obtenerPorCodigo(any()) }
        }
    }

    "reiniciar vuelve a dejar la cámara lista para escanear" {
        runTest(dispatcher) {
            val repo = mockk<ProductoRepository>()
            coEvery { repo.obtenerPorCodigo(any()) } returns aceite
            val viewModel = QrViewModel(repo)

            viewModel.onQrDetectado("ACE-001")
            advanceUntilIdle()
            viewModel.reiniciar()

            viewModel.estado.value.escaneando shouldBe true
            viewModel.estado.value.codigoLeido shouldBe null
            viewModel.estado.value.producto shouldBe null
        }
    }
})
