package com.example.tallerinventario

import com.example.tallerinventario.data.local.CredencialLocal
import com.example.tallerinventario.data.local.CredencialesStore
import com.example.tallerinventario.data.remote.UsuarioApiService
import com.example.tallerinventario.data.repository.AuthRepository
import com.example.tallerinventario.model.Rol
import com.example.tallerinventario.model.Usuario
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import retrofit2.HttpException
import java.io.IOException

// Se simulan el microservicio (UsuarioApiService) y el almacén local: no necesita servidor ni red
class AuthRepositoryTest : StringSpec({

    val admin = Usuario(1, "admin", "Administrador", Rol.ADMIN)

    /** Almacén simulado que además "recuerda" lo que se guarda. */
    fun almacenSimulado(guardada: CredencialLocal? = null): CredencialesStore {
        val store = mockk<CredencialesStore>()
        every { store.obtener(any()) } returns guardada
        every { store.guardar(any()) } just Runs
        every { store.eliminar(any()) } just Runs
        return store
    }

    "con servidor: devuelve el usuario y guarda la credencial local (sin la clave en texto)" {
        val api = mockk<UsuarioApiService>()
        coEvery { api.login(any()) } returns admin
        val guardada = slot<CredencialLocal>()
        val store = mockk<CredencialesStore>()
        every { store.guardar(capture(guardada)) } just Runs

        AuthRepository(api, store).login("admin", "taller2026") shouldBe admin

        guardada.captured.usuario shouldBe "admin"
        (guardada.captured.hash != "taller2026") shouldBe true
    }

    "con servidor: un 401 devuelve null y olvida la credencial local" {
        val api = mockk<UsuarioApiService>()
        coEvery { api.login(any()) } throws crearErrorHttp(401)
        val store = almacenSimulado()

        AuthRepository(api, store).login("admin", "mala") shouldBe null

        verify(exactly = 1) { store.eliminar("admin") }
    }

    "sin conexión: entra con la clave correcta usada en un inicio de sesión anterior" {
        val api = mockk<UsuarioApiService>()
        val guardada = slot<CredencialLocal>()
        val store = mockk<CredencialesStore>()
        every { store.guardar(capture(guardada)) } just Runs

        // 1) inicio de sesión con servidor
        coEvery { api.login(any()) } returns admin
        AuthRepository(api, store).login("admin", "taller2026")

        // 2) ahora el servidor no responde
        coEvery { api.login(any()) } throws IOException("sin red")
        every { store.obtener("admin") } returns guardada.captured

        AuthRepository(api, store).login("Admin", "taller2026") shouldBe admin
    }

    "sin conexión: una clave incorrecta devuelve null" {
        val api = mockk<UsuarioApiService>()
        val guardada = slot<CredencialLocal>()
        val store = mockk<CredencialesStore>()
        every { store.guardar(capture(guardada)) } just Runs
        coEvery { api.login(any()) } returns admin
        AuthRepository(api, store).login("admin", "taller2026")

        coEvery { api.login(any()) } throws IOException("sin red")
        every { store.obtener("admin") } returns guardada.captured

        AuthRepository(api, store).login("admin", "otraClave") shouldBe null
    }

    "sin conexión y sin inicio de sesión previo: propaga el error de conexión" {
        val api = mockk<UsuarioApiService>()
        coEvery { api.login(any()) } throws IOException("sin red")
        val store = almacenSimulado(guardada = null)

        shouldThrow<IOException> { AuthRepository(api, store).login("admin", "taller2026") }
    }

    "un error 500 del servidor también usa la credencial local si existe" {
        val api = mockk<UsuarioApiService>()
        val guardada = slot<CredencialLocal>()
        val store = mockk<CredencialesStore>()
        every { store.guardar(capture(guardada)) } just Runs
        coEvery { api.login(any()) } returns admin
        AuthRepository(api, store).login("admin", "taller2026")

        coEvery { api.login(any()) } throws crearErrorHttp(500)
        every { store.obtener("admin") } returns guardada.captured

        AuthRepository(api, store).login("admin", "taller2026") shouldBe admin
    }

    "un error 500 sin credencial local propaga el error" {
        val api = mockk<UsuarioApiService>()
        coEvery { api.login(any()) } throws crearErrorHttp(500)
        val store = almacenSimulado(guardada = null)

        shouldThrow<HttpException> { AuthRepository(api, store).login("admin", "taller2026") }
    }
})
