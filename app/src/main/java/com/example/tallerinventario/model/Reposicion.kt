package com.example.tallerinventario.model

data class Proveedor(
    val id: Int,
    val nombreComercial: String,
    val correo: String,
    val telefono: String
)

/** Productos que hay que pedir a un mismo proveedor. */
data class GrupoReposicion(
    val proveedor: Proveedor,
    val productos: List<Producto>
) {
    val asunto: String
        get() = "Solicitud de compra - Taller mecánico"

    /** Borrador del correo: la app NO lo envía, solo abre el cliente de correo para revisión. */
    val cuerpo: String
        get() = buildString {
            append("Estimados ${proveedor.nombreComercial}:\n\n")
            append("Solicitamos la compra de los siguientes productos:\n")
            productos.forEach {
                append("- ${it.nombre} (${it.codigo}): ${it.cantidadSugerida} unidades\n")
            }
            append("\nQuedamos atentos a su confirmación.\nSaludos cordiales.")
        }
}
