# Backend – Inventario del Taller (3 microservicios Spring Boot)

| Microservicio        | Puerto | Base de datos (H2 archivo) | Qué hace |
|----------------------|--------|----------------------------|----------|
| `inventario-service` | 8081   | `./data/inventariodb`      | Productos (CRUD), ubicación en bodega y ajuste de stock |
| `movimientos-service`| 8082   | `./data/movimientosdb`     | Registro de movimientos + historial. Llama a inventario para cambiar el stock |
| `usuarios-service`   | 8083   | `./data/usuariosdb`        | Login y CRUD de usuarios (roles ADMIN / USUARIO, claves cifradas con BCrypt) |

## Requisitos
- JDK 17 o superior (se usa JDK 21)
- IntelliJ IDEA (trae Maven incluido) o Maven instalado

## Levantar (el orden importa: primero inventario; usuarios es independiente)
**IntelliJ:** abrir cada carpeta como proyecto Maven → ejecutar `InventarioServiceApplication`, `MovimientosServiceApplication` y `UsuariosServiceApplication`.

**Terminal:** en cada carpeta ejecutar `mvn spring-boot:run`.

## Probar sin la app
- Lista de productos: http://localhost:8081/api/productos
- Historial: http://localhost:8082/api/movimientos
- Usuarios: http://localhost:8083/api/usuarios
- Consola de la BD: http://localhost:8081/h2-console  (JDBC URL `jdbc:h2:file:./data/inventariodb;AUTO_SERVER=TRUE`, usuario `sa`, clave vacía)

## Endpoints
**inventario-service**
- `GET    /api/productos`
- `POST   /api/productos`
- `PUT    /api/productos/{id}`
- `DELETE /api/productos/{id}`
- `PUT    /api/productos/{id}/ubicacion`
- `PATCH  /api/productos/codigo/{codigo}/stock?delta=N`   (lo usa movimientos-service)

**movimientos-service**
- `POST /api/movimientos`
- `GET  /api/movimientos`

**usuarios-service**
- `POST   /api/usuarios/login`
- `GET    /api/usuarios`
- `POST   /api/usuarios`
- `PUT    /api/usuarios/{id}`
- `DELETE /api/usuarios/{id}`

Al iniciar por primera vez se crea el administrador: **admin / taller2026**.
Reglas: no se puede eliminar ni degradar al último administrador.
