package com.taller.movimientos.model;

/** Tipo de movimiento y su efecto sobre el stock (factor +1 suma, -1 resta). */
public enum TipoMovimiento {
    INGRESO(1),       // compra / recepción
    DEVOLUCION(1),    // devolución de un cliente
    VENTA(-1),        // venta al cliente
    CONSUMO(-1),      // uso en un servicio mecánico
    AJUSTE(-1);       // ajuste a la baja (merma o corrección de inventario)

    private final int factor;

    TipoMovimiento(int factor) {
        this.factor = factor;
    }

    public int getFactor() {
        return factor;
    }
}
