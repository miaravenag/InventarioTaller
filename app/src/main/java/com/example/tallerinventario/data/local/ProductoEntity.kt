package com.example.tallerinventario.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Tabla "productos": copia local (caché) de lo que está en el microservicio.
 * El id es el mismo que genera el servidor.
 */
@Entity(
    tableName = "productos",
    indices = [Index(value = ["codigo"], unique = true)]
)
data class ProductoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val codigo: String,
    val nombre: String,
    val categoria: String,
    val cantidad: Int,
    val stockMinimo: Int,
    val marca: String = "",
    val proveedorId: Int = 1,
    val zona: String = "",
    val estante: String = "",
    val repisa: String = ""
)
