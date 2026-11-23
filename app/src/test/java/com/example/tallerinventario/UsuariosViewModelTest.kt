package com.example.tallerinventario

import com.example.tallerinventario.data.repository.UsuarioRepository
import com.example.tallerinventario.model.CrearUsuarioRequest
import com.example.tallerinventario.model.EditarUsuarioRequest
import com.example.tallerinventario.model.Rol
import com.example.tallerinventario.model.Usuario
import com.example.tallerinventario.ui.usuario.UsuariosViewModel

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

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
class UsuariosViewModelTest : StringSpec({

    val dispatcher = StandardTestDispatcher()

    beforeSpec {
        Dispatchers.setMain(dispatcher)
    }

    afterSpec {
        Dispatchers.resetMain()
    }

    val admin = Usuario(1, "admin", "Administrador", Rol.ADMIN)
    val bodeguero = Usuario(2, "bodega1", "Juan Bodega", Rol.USUARIO)

    fun repositorioFalso(): UsuarioRepository {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.listar() } returns listOf(admin, bodeguero)
        return repo
    }

    "al abrir la pantalla carga la lista de usuarios del microservicio" {
        runTest(dispatcher) {
            val viewModel = UsuariosViewModel(repositorioFalso())
            advanceUntilIdle()

            viewModel.estado.value.usuarios shouldBe listOf(admin, bodeguero)
            viewModel.estado.value.cargando shouldBe false
        }
    }

    "crear un usuario con datos inválidos muestra errores y NO llama al servidor" {
        runTest(dispatcher) {
            val repo = repositorioFalso()
            val viewModel = UsuariosViewModel(repo)
            advanceUntilIdle()

            viewModel.nuevo()
            viewModel.onUsuarioChange("ab")      // muy corto
            viewModel.onClaveChange("123")       // menos de 4 caracteres
            viewModel.guardar()
            advanceUntilIdle()

            val formulario = viewModel.estado.value.formulario!!
            (formulario.usuarioError != null) shouldBe true
            formulario.nombreError shouldBe "El nombre es obligatorio"
            (formulario.claveError != null) shouldBe true
            coVerify(exactly = 0) { repo.crear(any()) }
        }
    }

    "crear un usuario válido lo envía al microservicio y cierra el formulario" {
        runTest(dispatcher) {
            val repo = repositorioFalso()
            coEvery { repo.crear(any()) } returns bodeguero
            val viewModel = UsuariosViewModel(repo)
            advanceUntilIdle()

            viewModel.nuevo()
            viewModel.onUsuarioChange("Bodega1")        // se envía en minúsculas
            viewModel.onNombreChange("Juan Bodega")
            viewModel.onClaveChange("clave123")
            viewModel.guardar()
            advanceUntilIdle()

            coVerify(exactly = 1) {
                repo.crear(CrearUsuarioRequest("bodega1", "Juan Bodega", "clave123", Rol.USUARIO))
            }
            viewModel.estado.value.formulario shouldBe null
            viewModel.estado.value.mensaje shouldBe "Usuario guardado correctamente"
        }
    }

    "editar sin escribir una clave nueva no envía clave (se conserva la anterior)" {
        runTest(dispatcher) {
            val repo = repositorioFalso()
            coEvery { repo.editar(any(), any()) } returns bodeguero
            val viewModel = UsuariosViewModel(repo)
            advanceUntilIdle()

            viewModel.editar(bodeguero)
            viewModel.onNombreChange("Juan Pérez")
            viewModel.onRolChange(Rol.ADMIN)
            viewModel.guardar()
            advanceUntilIdle()

            coVerify(exactly = 1) {
                repo.editar(2, EditarUsuarioRequest("Juan Pérez", Rol.ADMIN, null))
            }
        }
    }

    "eliminar un usuario llama al servicio con su id" {
        runTest(dispatcher) {
            val repo = repositorioFalso()
            coEvery { repo.eliminar(any()) } just Runs
            val viewModel = UsuariosViewModel(repo)
            advanceUntilIdle()

            viewModel.eliminar(2)
            advanceUntilIdle()

            coVerify(exactly = 1) { repo.eliminar(2) }
            viewModel.estado.value.mensaje shouldBe "Usuario eliminado"
        }
    }
})
