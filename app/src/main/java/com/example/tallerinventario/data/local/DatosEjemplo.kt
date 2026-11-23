package com.example.tallerinventario.data.local

/** Productos FICTICIOS para pruebas y demostración (se envían al microservicio) */
object DatosEjemplo {
    val productos = listOf(
        ProductoEntity(codigo = "ACE-001", nombre = "Aceite motor 5W-30 1L", categoria = "Lubricantes", cantidad = 24, stockMinimo = 10, marca = "Mobil", proveedorId = 1, zona = "A", estante = "1", repisa = "1"),
        ProductoEntity(codigo = "ACE-002", nombre = "Aceite motor 10W-40 1L", categoria = "Lubricantes", cantidad = 8, stockMinimo = 10, marca = "Castrol", proveedorId = 1, zona = "A", estante = "1", repisa = "2"),
        ProductoEntity(codigo = "FIL-001", nombre = "Filtro de aire", categoria = "Filtros", cantidad = 12, stockMinimo = 5, marca = "Bosch", proveedorId = 2, zona = "B", estante = "2", repisa = "1"),
        ProductoEntity(codigo = "FIL-002", nombre = "Filtro de aceite", categoria = "Filtros", cantidad = 4, stockMinimo = 6, marca = "Bosch", proveedorId = 2, zona = "B", estante = "2", repisa = "2"),
        ProductoEntity(codigo = "FIL-003", nombre = "Filtro de combustible", categoria = "Filtros", cantidad = 0, stockMinimo = 3, marca = "Mann", proveedorId = 2, zona = "B", estante = "2", repisa = "3"),
        ProductoEntity(codigo = "LIQ-001", nombre = "Líquido de frenos DOT4", categoria = "Líquidos", cantidad = 15, stockMinimo = 6, marca = "Total", proveedorId = 3, zona = "C", estante = "1", repisa = "1"),
        ProductoEntity(codigo = "LIQ-002", nombre = "Refrigerante 50/50 1L", categoria = "Líquidos", cantidad = 3, stockMinimo = 5, marca = "Prestone", proveedorId = 3, zona = "C", estante = "1", repisa = "2"),
        ProductoEntity(codigo = "BUJ-001", nombre = "Bujía de iridio", categoria = "Repuestos", cantidad = 20, stockMinimo = 8, marca = "NGK", proveedorId = 4, zona = "D", estante = "1", repisa = "1"),
        ProductoEntity(codigo = "BAT-001", nombre = "Batería 12V 45Ah", categoria = "Repuestos", cantidad = 2, stockMinimo = 2, marca = "Moura", proveedorId = 4, zona = "D", estante = "3", repisa = "1"),
        ProductoEntity(codigo = "ESC-001", nombre = "Escobillas limpiaparabrisas", categoria = "Repuestos", cantidad = 6, stockMinimo = 4, marca = "Bosch", proveedorId = 4, zona = "D", estante = "2", repisa = "1"),
        ProductoEntity(codigo = "ADI-001", nombre = "Aditivo limpia inyectores", categoria = "Aditivos", cantidad = 9, stockMinimo = 4, marca = "Wynn's", proveedorId = 5, zona = "E", estante = "1", repisa = "1"),
        ProductoEntity(codigo = "LIM-001", nombre = "Desengrasante multiuso", categoria = "Limpieza", cantidad = 0, stockMinimo = 2, marca = "Sonax", proveedorId = 5, zona = "E", estante = "2", repisa = "1")
    )
}
