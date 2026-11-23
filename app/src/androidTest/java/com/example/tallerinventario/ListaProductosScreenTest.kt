package com.example.tallerinventario

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText

import com.example.tallerinventario.data.repository.ProductoRepository
import com.example.tallerinventario.model.Producto
import com.example.tallerinventario.ui.producto.ListaProductosScreen
import com.example.tallerinventario.ui.producto.ProductoViewModel

import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.mockk

import kotlinx.coroutines.flow.flowOf

import org.junit.Rule
import org.junit.Test

class ListaProductosScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun los_productos_deben_aparecer_en_pantalla() {

        // Datos simulados
        val fakeProductos = listOf(
            Producto(1, "ACE-001", "Aceite motor 5W-30 1L", "Lubricantes", cantidad = 24, stockMinimo = 10),
            Producto(2, "FIL-002", "Filtro de aceite", "Filtros", cantidad = 4, stockMinimo = 6)
        )

        // Simulamos el repositorio (sin Room ni microservicio)
        val fakeRepository = mockk<ProductoRepository>()
        every { fakeRepository.observarProductos(any()) } returns flowOf(fakeProductos)
        coEvery { fakeRepository.sincronizar() } just Runs

        // Creamos el ViewModel con el repositorio simulado
        val fakeViewModel = ProductoViewModel(fakeRepository)

        // Renderizamos la interfaz
        composeRule.setContent {
            ListaProductosScreen(
                viewModel = fakeViewModel,
                onAgregar = {},
                onEditar = {},
                onEscanearQr = {},
                onVolver = {}
            )
        }

        // Esperamos que aparezcan los productos
        composeRule.waitUntil(timeoutMillis = 10000) {
            composeRule.onAllNodes(hasText("Aceite motor 5W-30 1L"))
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Verificamos los nombres
        composeRule.onNodeWithText("Aceite motor 5W-30 1L").assertIsDisplayed()
        composeRule.onNodeWithText("Filtro de aceite").assertIsDisplayed()
    }
}
