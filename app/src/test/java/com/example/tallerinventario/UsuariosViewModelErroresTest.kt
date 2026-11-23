package com.example.tallerinventario

import com.example.tallerinventario.data.repository.UsuarioRepository
import com.example.tallerinventario.model.Rol
import com.example.tallerinventario.model.Usuario
import com.example.tallerinventario.ui.usuario.UsuariosViewModel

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
class UsuariosViewModelErroresTest : StringSpec({

    val dispatcher = StandardTestDispatcher()

    beforeSpec { Dispatchers.setMain(dispatcher) }
    afterSpec { Dispatchers.resetMain() }

    val admin = Usuario(1, "admin", "Administrador", Rol.ADMIN)

    fun repositorioFalso(): UsuarioRepository {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.listar() } returns listOf(admin)
        return repo
    }

    "si no hay conexión al cargar la lista, muestra el error" {
        runTest(dispatcher) {
            val repo = mockk<UsuarioRepository>()
            coEvery { repo.listar() } throws RuntimeException("sin red")
            val viewModel = UsuariosViewModel(repo)
            advanceUntilIdle()

            viewModel.estado.value.error shouldBe "No se pudo conectar con el servidor de usuarios."
            viewModel.estado.value.cargando shouldBe false
        }
    }

    "crear un usuario repetido muestra el mensaje que envía el servidor en el formulario" {
        runTest(dispatcher) {
            val repo = repositorioFalso()
            coEvery { repo.crear(any()) } throws crearErrorHttp(409, """{"mensaje":"Ya existe el usuario bodega1"}""")
            val viewModel = UsuariosViewModel(repo)
            advanceUntilIdle()

            viewModel.nuevo()
            viewModel.onUsuarioChange("bodega1")
            viewModel.onNombreChange("Juan")
            viewModel.onClaveChange("clave123")
            viewModel.guardar()
            advanceUntilIdle()

            val formulario = viewModel.estado.value.formulario!!
            formulario.errorServidor shouldBe "Ya existe el usuario bodega1"
            formulario.guardando shouldBe false
        }
    }

    "si el servidor responde sin el formato esperado, muestra el código del error" {
        runTest(dispatcher) {
            val repo = repositorioFalso()
            coEvery { repo.crear(any()) } throws crearErrorHttp(500, "no es json")
            val viewModel = UsuariosViewModel(repo)
            advanceUntilIdle()

            viewModel.nuevo()
            viewModel.onUsuarioChange("bodega1")
            viewModel.onNombreChange("Juan")
            viewModel.onClaveChange("clave123")
            viewModel.guardar()
            advanceUntilIdle()

            viewModel.estado.value.formulario!!.errorServidor shouldBe "Error del servidor (500)"
        }
    }

    "eliminar al último administrador muestra el mensaje del servidor" {
        runTest(dispatcher) {
            val repo = repositorioFalso()
            coEvery { repo.eliminar(any()) } throws
                crearErrorHttp(409, """{"mensaje":"No se puede eliminar al último administrador"}""")
            val viewModel = UsuariosViewModel(repo)
            advanceUntilIdle()

            viewModel.eliminar(1)
            advanceUntilIdle()

            viewModel.estado.value.error shouldBe "No se puede eliminar al último administrador"
        }
    }

    "sin conexión al eliminar muestra el aviso de conexión" {
        runTest(dispatcher) {
            val repo = repositorioFalso()
            coEvery { repo.eliminar(any()) } throws RuntimeException("sin red")
            val viewModel = UsuariosViewModel(repo)
            advanceUntilIdle()

            viewModel.eliminar(1)
            advanceUntilIdle()

            viewModel.estado.value.error shouldBe "No se pudo conectar con el servidor de usuarios."
        }
    }

    "editar abre el formulario con los datos del usuario y cerrar lo quita" {
        runTest(dispatcher) {
            val viewModel = UsuariosViewModel(repositorioFalso())
            advanceUntilIdle()

            viewModel.editar(admin)
            val formulario = viewModel.estado.value.formulario!!
            formulario.esNuevo shouldBe false
            formulario.usuario shouldBe "admin"
            formulario.rol shouldBe Rol.ADMIN

            viewModel.cerrarFormulario()
            viewModel.estado.value.formulario shouldBe null
        }
    }

    "al editar, una clave nueva demasiado corta muestra error" {
        runTest(dispatcher) {
            val viewModel = UsuariosViewModel(repositorioFalso())
            advanceUntilIdle()

            viewModel.editar(admin)
            viewModel.onClaveChange("12")
            viewModel.guardar()

            viewModel.estado.value.formulario!!.claveError shouldBe "La clave debe tener al menos 4 caracteres"
        }
    }
})
