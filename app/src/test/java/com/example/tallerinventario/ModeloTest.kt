package com.example.tallerinventario

import com.example.tallerinventario.model.Producto
import com.example.tallerinventario.ui.producto.FiltroStock
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class ModeloTest : StringSpec({

    val disponible = Producto(codigo = "A", nombre = "a", categoria = "c", cantidad = 10, stockMinimo = 3)
    val bajo = Producto(codigo = "B", nombre = "b", categoria = "c", cantidad = 2, stockMinimo = 3)
    val agotado = Producto(codigo = "C", nombre = "c", categoria = "c", cantidad = 0, stockMinimo = 3)

    "cada filtro de la lista acepta solo los productos que corresponden" {
        FiltroStock.TODOS.acepta(disponible) shouldBe true
        FiltroStock.STOCK_BAJO.acepta(bajo) shouldBe true
        FiltroStock.STOCK_BAJO.acepta(agotado) shouldBe false
        FiltroStock.AGOTADOS.acepta(agotado) shouldBe true
        FiltroStock.AGOTADOS.acepta(disponible) shouldBe false
    }

    "requiereReposicion es true con stock bajo o agotado, y false con stock suficiente" {
        disponible.requiereReposicion shouldBe false
        bajo.requiereReposicion shouldBe true
        agotado.requiereReposicion shouldBe true
    }

    "la cantidad sugerida nunca baja de 1" {
        Producto(codigo = "D", nombre = "d", categoria = "c", cantidad = 5, stockMinimo = 0).cantidadSugerida shouldBe 1
    }

    "la ubicación se muestra como texto o 'Sin ubicación' si no tiene" {
        disponible.ubicacionTexto shouldBe "Sin ubicación"
        disponible.copy(zona = "A", estante = "2", repisa = "3").ubicacionTexto shouldBe "Zona A · Estante 2 · Repisa 3"
    }
})
