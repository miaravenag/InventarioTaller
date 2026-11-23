package com.example.tallerinventario

import com.example.tallerinventario.data.remote.CompanyDto
import com.example.tallerinventario.data.remote.MovimientoApiService
import com.example.tallerinventario.data.remote.ProveedorApiService
import com.example.tallerinventario.data.remote.ProveedorDto
import com.example.tallerinventario.data.remote.UsuarioApiService
import com.example.tallerinventario.data.repository.MovimientoRepository
import com.example.tallerinventario.data.repository.ProveedorRepository
import com.example.tallerinventario.data.repository.UsuarioRepository
import com.example.tallerinventario.model.CrearUsuarioRequest
import com.example.tallerinventario.model.EditarUsuarioRequest
import com.example.tallerinventario.model.Movimiento
import com.example.tallerinventario.model.MovimientoRequest
import com.example.tallerinventario.model.Proveedor
import com.example.tallerinventario.model.Rol
import com.example.tallerinventario.model.TipoMovimiento
import com.example.tallerinventario.model.Usuario

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk

class RepositoriosRemotosTest : StringSpec({

    // ---------------- API externa de proveedores ----------------
    "ProveedorRepository convierte la API externa al modelo usando el nombre de la empresa" {
        val api = mockk<ProveedorApiService>()
        coEvery { api.obtenerProveedores() } returns listOf(
            ProveedorDto(1, "Leanne Graham", "leanne@mail.cl", "111", CompanyDto("Romaguera-Crona")),
            ProveedorDto(2, "Ervin Howell", "ervin@mail.cl", "222", null)
        )

        ProveedorRepository(api).obtenerProveedores() shouldBe listOf(
            Proveedor(1, "Romaguera-Crona", "leanne@mail.cl", "111"),
            Proveedor(2, "Ervin Howell", "ervin@mail.cl", "222")   // sin empresa: usa el nombre
        )
    }

    // ---------------- Microservicio de movimientos ----------------
    "MovimientoRepository envía el movimiento y entrega el historial del microservicio" {
        val api = mockk<MovimientoApiService>()
        val request = MovimientoRequest("ACE-001", TipoMovimiento.VENTA, 2, "")
        val movimiento = Movimiento(1, "ACE-001", "Aceite", TipoMovimiento.VENTA, 2, 22, null, "2026-11-21T10:00:00")
        coEvery { api.registrarMovimiento(request) } returns movimiento
        coEvery { api.obtenerHistorial() } returns listOf(movimiento)
        val repo = MovimientoRepository(api)

        repo.registrar(request) shouldBe movimiento
        repo.obtenerHistorial() shouldBe listOf(movimiento)
    }

    // ---------------- Microservicio de usuarios ----------------
    "UsuarioRepository delega el CRUD en el microservicio de usuarios" {
        val api = mockk<UsuarioApiService>()
        val usuario = Usuario(2, "bodega1", "Juan Bodega", Rol.USUARIO)
        val crear = CrearUsuarioRequest("bodega1", "Juan Bodega", "clave123", Rol.USUARIO)
        val editar = EditarUsuarioRequest("Juan Pérez", Rol.ADMIN, null)
        coEvery { api.obtenerUsuarios() } returns listOf(usuario)
        coEvery { api.crearUsuario(crear) } returns usuario
        coEvery { api.editarUsuario(2L, editar) } returns usuario
        coEvery { api.eliminarUsuario(2L) } just Runs
        val repo = UsuarioRepository(api)

        repo.listar() shouldBe listOf(usuario)
        repo.crear(crear) shouldBe usuario
        repo.editar(2L, editar) shouldBe usuario
        repo.eliminar(2L)
        coVerify(exactly = 1) { api.eliminarUsuario(2L) }
    }
})
