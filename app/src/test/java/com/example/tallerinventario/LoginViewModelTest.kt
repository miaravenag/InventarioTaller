package com.example.tallerinventario

import com.example.tallerinventario.data.repository.AuthRepository
import com.example.tallerinventario.model.Rol
import com.example.tallerinventario.model.Usuario
import com.example.tallerinventario.ui.login.LoginViewModel

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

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
class LoginViewModelTest : StringSpec({

    val dispatcher = StandardTestDispatcher()

    beforeSpec {
        Dispatchers.setMain(dispatcher)
    }

    afterSpec {
        Dispatchers.resetMain()
    }

    "con los campos vacíos muestra errores y NO consulta al servidor" {
        runTest(dispatcher) {
            val repo = mockk<AuthRepository>()
            val viewModel = LoginViewModel(repo)

            viewModel.iniciarSesion()
            advanceUntilIdle()

            viewModel.estado.value.usuarioError shouldBe "Ingresa tu usuario"
            viewModel.estado.value.claveError shouldBe "Ingresa tu contraseña"
            coVerify(exactly = 0) { repo.login(any(), any()) }
        }
    }

    "con credenciales correctas guarda la sesión del usuario y su rol" {
        runTest(dispatcher) {
            val repo = mockk<AuthRepository>()
            coEvery { repo.login("admin", "taller2026") } returns Usuario(1, "admin", "Administrador", Rol.ADMIN)
            val viewModel = LoginViewModel(repo)

            viewModel.onUsuarioChange("admin")
            viewModel.onClaveChange("taller2026")
            viewModel.iniciarSesion()
            advanceUntilIdle()

            viewModel.estado.value.loginExitoso shouldBe true
            viewModel.estado.value.usuarioActual?.rol shouldBe Rol.ADMIN
        }
    }

    "con credenciales incorrectas muestra el error y no inicia sesión" {
        runTest(dispatcher) {
            val repo = mockk<AuthRepository>()
            coEvery { repo.login(any(), any()) } returns null
            val viewModel = LoginViewModel(repo)

            viewModel.onUsuarioChange("admin")
            viewModel.onClaveChange("mala")
            viewModel.iniciarSesion()
            advanceUntilIdle()

            viewModel.estado.value.loginExitoso shouldBe false
            viewModel.estado.value.errorGeneral shouldBe "Usuario o contraseña incorrectos"
        }
    }

    "si el servidor no responde muestra un error de conexión" {
        runTest(dispatcher) {
            val repo = mockk<AuthRepository>()
            coEvery { repo.login(any(), any()) } throws RuntimeException("sin red")
            val viewModel = LoginViewModel(repo)

            viewModel.onUsuarioChange("admin")
            viewModel.onClaveChange("taller2026")
            viewModel.iniciarSesion()
            advanceUntilIdle()

            viewModel.estado.value.loginExitoso shouldBe false
            viewModel.estado.value.errorGeneral!! shouldContain "No se pudo conectar"
        }
    }
})
