package com.example.tallerinventario

import com.example.tallerinventario.data.repository.ProductoRepository
import com.example.tallerinventario.model.Producto
import com.example.tallerinventario.ui.producto.FiltroStock
import com.example.tallerinventario.ui.producto.ProductoViewModel
import com.example.tallerinventario.ui.producto.ResumenInventario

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
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class ProductoViewModelFlujosTest : StringSpec({

    val dispatcher = StandardTestDispatcher()

    beforeSpec { Dispatchers.setMain(dispatcher) }
    afterSpec { Dispatchers.resetMain() }

    fun repositorioFalso(productos: List<Producto> = emptyList()): ProductoRepository {
        val repo = mockk<ProductoRepository>()
        every { repo.observarProductos(any()) } returns flowOf(productos)
        coEvery { repo.sincronizar() } just Runs
        return repo
    }

    fun llenarFormularioValido(viewModel: ProductoViewModel) {
        viewModel.onCodigoChange("ace-009")
        viewModel.onNombreChange("Aceite de prueba")
        viewModel.onCategoriaChange("Lubricantes")
        viewModel.onMarcaChange("Mobil")
        viewModel.onCantidadChange("10")
        viewModel.onStockMinimoChange("4")
        viewModel.onProveedorChange("1")
    }

    // ------------------------- VALIDACIONES -------------------------
    "formulario vacío: marca, cantidad, mínimo y proveedor son obligatorios" {
        runTest(dispatcher) {
            val viewModel = ProductoViewModel(repositorioFalso())
            advanceUntilIdle()

            viewModel.guardar()

            val f = viewModel.formState.value
            f.marcaError shouldBe "La marca es obligatoria"
            f.cantidadError shouldBe "La cantidad es obligatoria"
            f.stockMinimoError shouldBe "La existencia mínima es obligatoria"
            f.proveedorError shouldBe "El proveedor es obligatorio"
        }
    }

    "números negativos o con letras muestran el error correspondiente" {
        runTest(dispatcher) {
            val viewModel = ProductoViewModel(repositorioFalso())
            advanceUntilIdle()

            llenarFormularioValido(viewModel)
            viewModel.onCantidadChange("-5")
            viewModel.onStockMinimoChange("abc")
            viewModel.onProveedorChange("0")
            viewModel.guardar()

            val f = viewModel.formState.value
            f.cantidadError shouldBe "La cantidad no puede ser negativa"
            f.stockMinimoError shouldBe "La existencia mínima debe ser un número entero"
            f.proveedorError shouldBe "El proveedor debe ser 1 o mayor"
        }
    }

    "un proveedor con letras muestra que debe ser número entero" {
        runTest(dispatcher) {
            val viewModel = ProductoViewModel(repositorioFalso())
            advanceUntilIdle()

            llenarFormularioValido(viewModel)
            viewModel.onProveedorChange("uno")
            viewModel.guardar()

            viewModel.formState.value.proveedorError shouldBe "El proveedor debe ser un número entero"
        }
    }

    "al escribir en un campo se limpia su error" {
        runTest(dispatcher) {
            val viewModel = ProductoViewModel(repositorioFalso())
            advanceUntilIdle()

            viewModel.guardar()
            viewModel.onCodigoChange("A")

            viewModel.formState.value.codigoError shouldBe null
        }
    }

    // ------------------------- GUARDAR -------------------------
    "un código repetido muestra error y NO se guarda" {
        runTest(dispatcher) {
            val repo = repositorioFalso()
            coEvery { repo.existeCodigo(any(), any()) } returns true
            val viewModel = ProductoViewModel(repo)
            advanceUntilIdle()

            llenarFormularioValido(viewModel)
            viewModel.guardar()
            advanceUntilIdle()

            viewModel.formState.value.codigoError shouldBe "Ya existe un producto con este código"
            coVerify(exactly = 0) { repo.guardar(any()) }
        }
    }

    "el producto se envía normalizado (código en mayúsculas y números convertidos)" {
        runTest(dispatcher) {
            val repo = repositorioFalso()
            coEvery { repo.existeCodigo(any(), any()) } returns false
            coEvery { repo.guardar(any()) } just Runs
            val viewModel = ProductoViewModel(repo)
            advanceUntilIdle()

            llenarFormularioValido(viewModel)
            viewModel.guardar()
            advanceUntilIdle()

            coVerify(exactly = 1) {
                repo.guardar(
                    Producto(
                        id = 0, codigo = "ACE-009", nombre = "Aceite de prueba", categoria = "Lubricantes",
                        cantidad = 10, stockMinimo = 4, marca = "Mobil", proveedorId = 1
                    )
                )
            }
        }
    }

    // ------------------------- FORMULARIO -------------------------
    "iniciar el formulario en modo edición carga los datos del producto" {
        runTest(dispatcher) {
            val repo = repositorioFalso()
            coEvery { repo.obtenerPorId(7L) } returns
                Producto(7, "ACE-001", "Aceite", "Lubricantes", 24, 10, "Mobil", 3)
            val viewModel = ProductoViewModel(repo)
            advanceUntilIdle()

            viewModel.iniciarFormulario(id = 7L)
            advanceUntilIdle()

            val f = viewModel.formState.value
            f.esEdicion shouldBe true
            f.codigo shouldBe "ACE-001"
            f.cantidad shouldBe "24"
            f.marca shouldBe "Mobil"
            f.proveedorId shouldBe "3"
        }
    }

    "iniciar el formulario nuevo deja el código (del QR) en mayúsculas y sin espacios" {
        runTest(dispatcher) {
            val viewModel = ProductoViewModel(repositorioFalso())
            advanceUntilIdle()

            viewModel.iniciarFormulario(codigo = " ace-9 ")

            viewModel.formState.value.codigo shouldBe "ACE-9"
            viewModel.formState.value.esEdicion shouldBe false
        }
    }

    "limpiarFormulario deja el formulario vacío" {
        runTest(dispatcher) {
            val viewModel = ProductoViewModel(repositorioFalso())
            advanceUntilIdle()

            llenarFormularioValido(viewModel)
            viewModel.limpiarFormulario()

            viewModel.formState.value.codigo shouldBe ""
        }
    }

    // ------------------------- ELIMINAR -------------------------
    "eliminar llama al repositorio con el id y marca guardadoExitosamente" {
        runTest(dispatcher) {
            val repo = repositorioFalso()
            coEvery { repo.obtenerPorId(5L) } returns Producto(5, "X-1", "X", "C", 1, 1)
            coEvery { repo.eliminar(5L) } just Runs
            val viewModel = ProductoViewModel(repo)
            advanceUntilIdle()

            viewModel.iniciarFormulario(id = 5L)
            advanceUntilIdle()
            viewModel.eliminar()
            advanceUntilIdle()

            coVerify(exactly = 1) { repo.eliminar(5L) }
            viewModel.formState.value.guardadoExitosamente shouldBe true
        }
    }

    "eliminar sin un producto en edición no llama al servidor" {
        runTest(dispatcher) {
            val repo = repositorioFalso()
            val viewModel = ProductoViewModel(repo)
            advanceUntilIdle()

            viewModel.eliminar()
            advanceUntilIdle()

            coVerify(exactly = 0) { repo.eliminar(any()) }
        }
    }

    "si el servidor falla al eliminar, muestra un error y no se cierra la app" {
        runTest(dispatcher) {
            val repo = repositorioFalso()
            coEvery { repo.obtenerPorId(5L) } returns Producto(5, "X-1", "X", "C", 1, 1)
            coEvery { repo.eliminar(any()) } throws RuntimeException("sin red")
            val viewModel = ProductoViewModel(repo)
            advanceUntilIdle()

            viewModel.iniciarFormulario(id = 5L)
            advanceUntilIdle()
            viewModel.eliminar()
            advanceUntilIdle()

            viewModel.formState.value.errorGeneral shouldBe "No se pudo eliminar el producto. Intenta nuevamente."
            viewModel.formState.value.guardadoExitosamente shouldBe false
        }
    }

    // ------------------------- CONEXIÓN -------------------------
    "si el servidor no responde al iniciar, muestra el aviso; al reintentar y funcionar, lo quita" {
        runTest(dispatcher) {
            val repo = repositorioFalso()
            coEvery { repo.sincronizar() } throws RuntimeException("sin red")
            val viewModel = ProductoViewModel(repo)
            advanceUntilIdle()

            viewModel.errorConexion.value shouldBe
                "Sin conexión con el servidor. Se muestran los datos guardados en el dispositivo."

            coEvery { repo.sincronizar() } just Runs
            viewModel.sincronizar()
            advanceUntilIdle()

            viewModel.errorConexion.value shouldBe null
        }
    }

    "cargarEjemplos llama al repositorio y, si falla, muestra el aviso de conexión" {
        runTest(dispatcher) {
            val repo = repositorioFalso()
            coEvery { repo.cargarEjemplos() } just Runs
            val viewModel = ProductoViewModel(repo)
            advanceUntilIdle()

            viewModel.cargarEjemplos()
            advanceUntilIdle()
            coVerify(exactly = 1) { repo.cargarEjemplos() }
            viewModel.errorConexion.value shouldBe null

            coEvery { repo.cargarEjemplos() } throws RuntimeException("sin red")
            viewModel.cargarEjemplos()
            advanceUntilIdle()
            (viewModel.errorConexion.value != null) shouldBe true
        }
    }

    "actualizarUbicacion llama al repositorio y, si falla, avisa" {
        runTest(dispatcher) {
            val repo = repositorioFalso()
            coEvery { repo.actualizarUbicacion(any(), any(), any(), any()) } just Runs
            val viewModel = ProductoViewModel(repo)
            advanceUntilIdle()

            viewModel.actualizarUbicacion(1L, "A", "2", "3")
            advanceUntilIdle()
            coVerify(exactly = 1) { repo.actualizarUbicacion(1L, "A", "2", "3") }

            coEvery { repo.actualizarUbicacion(any(), any(), any(), any()) } throws RuntimeException("sin red")
            viewModel.actualizarUbicacion(1L, "B", "1", "1")
            advanceUntilIdle()
            viewModel.errorConexion.value shouldBe
                "No se pudo guardar la ubicación. Revisa la conexión con el servidor."
        }
    }

    // ------------------------- LISTA Y RESUMEN -------------------------
    "el filtro Agotados deja solo los productos sin stock y el resumen cuenta cada estado" {
        runTest(dispatcher) {
            val productos = listOf(
                Producto(1, "A-1", "Uno", "C", cantidad = 10, stockMinimo = 3),   // disponible
                Producto(2, "B-1", "Dos", "C", cantidad = 2, stockMinimo = 3),    // stock bajo
                Producto(3, "C-1", "Tres", "C", cantidad = 0, stockMinimo = 3)    // agotado
            )
            val viewModel = ProductoViewModel(repositorioFalso(productos))

            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.listaState.collect { } }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.resumen.collect { } }

            viewModel.onFiltroChange(FiltroStock.AGOTADOS)
            viewModel.onBusquedaChange("tres")
            advanceUntilIdle()

            viewModel.listaState.value.productos.map { it.codigo } shouldBe listOf("C-1")
            viewModel.listaState.value.busqueda shouldBe "tres"
            viewModel.resumen.value shouldBe ResumenInventario(total = 3, stockBajo = 1, agotados = 1)
        }
    }
})
