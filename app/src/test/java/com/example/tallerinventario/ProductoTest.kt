package com.example.tallerinventario

import com.example.tallerinventario.model.EstadoStock
import com.example.tallerinventario.model.GrupoReposicion
import com.example.tallerinventario.model.Producto
import com.example.tallerinventario.model.Proveedor
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

// Pruebas de la lógica pura del modelo (no necesita mocks)
class ProductoTest : StringSpec({

    fun producto(cantidad: Int, minimo: Int) = Producto(
        codigo = "ACE-001", nombre = "Aceite", categoria = "Lubricantes",
        cantidad = cantidad, stockMinimo = minimo
    )

    "estado AGOTADO cuando la cantidad es 0" {
        producto(cantidad = 0, minimo = 3).estadoStock shouldBe EstadoStock.AGOTADO
    }

    "estado STOCK_BAJO cuando la cantidad es menor o igual al mínimo" {
        producto(cantidad = 3, minimo = 3).estadoStock shouldBe EstadoStock.STOCK_BAJO
    }

    "estado DISPONIBLE cuando la cantidad supera el mínimo" {
        producto(cantidad = 10, minimo = 3).estadoStock shouldBe EstadoStock.DISPONIBLE
    }

    "la cantidad sugerida repone hasta el doble del mínimo" {
        producto(cantidad = 4, minimo = 6).cantidadSugerida shouldBe 8
    }

    "el borrador de correo incluye el proveedor y los productos a pedir" {
        val grupo = GrupoReposicion(
            Proveedor(1, "Proveedor Uno", "uno@correo.cl", "123"),
            listOf(producto(cantidad = 4, minimo = 6))
        )
        grupo.cuerpo shouldContain "Proveedor Uno"
        grupo.cuerpo shouldContain "ACE-001"
        grupo.cuerpo shouldContain "8 unidades"
    }
})
