# Inventario Taller

Aplicación móvil Android para la **gestión de inventario, ventas y reposición de un taller mecánico automotriz**.
Permite registrar productos, movimientos de stock, ubicación en bodega y preparar la reposición con proveedores,
conectándose a **3 microservicios propios en Spring Boot** y a **una API externa** de proveedores.

> Proyecto académico – DSY1105 Desarrollo de Aplicaciones Móviles (Evaluación Parcial 4 / 5).

## 1. Nombre del proyecto
**Inventario Taller** (Gestión móvil de inventario, ventas y reposición automotriz).

## 2. Integrantes
| Integrante | Rol |
|---|---|
| Miguel Aravena | Desarrollo de la app móvil, microservicios, pruebas unitarias, APK firmado |

## 3. Funcionalidades
- **Inicio de sesión** validado contra el microservicio de usuarios (claves cifradas con BCrypt).
- **Gestión de usuarios** (solo rol Administrador): crear, listar, editar y eliminar usuarios, con roles Administrador / Usuario.
- **Productos e inventario**: crear, editar, eliminar y buscar productos (código, nombre, categoría, marca, cantidad, existencia mínima, proveedor). Filtros de stock bajo y agotados.
- **Movimientos**: ingreso, venta, consumo, devolución y ajuste. El stock se actualiza en el servidor y se rechaza si es insuficiente. Historial de movimientos.
- **Ubicación en bodega**: consultar y cambiar zona, estante y repisa de cada producto.
- **Reposición**: detecta productos agotados o bajo el mínimo, calcula la cantidad sugerida, los agrupa por proveedor (consultados en la API externa) y abre el cliente de correo con un borrador (no se envía automáticamente).
- **Lectura de código QR** para ubicar un producto.
- **Funcionamiento sin conexión (parcial)**: Room guarda una copia local de los productos para consultarlos, y quien ya inició sesión una vez puede volver a entrar sin servidor (credencial local con hash y sal). Crear, editar o registrar movimientos requiere el servidor.

## Tecnologías
Kotlin · Jetpack Compose · MVVM · Room (copia local) · Retrofit + Gson · Spring Boot 3.3 (Java 17+) · Spring Data JPA · H2 · BCrypt ·
Pruebas: Kotest, MockK, JUnit 5.

## Arquitectura
```
App Android (MVVM)                      Microservicios Spring Boot
 ui (Screens + ViewModels)  ──Retrofit──▶ inventario-service  :8081  (BD H2)
 data/repository                         movimientos-service :8082  (BD H2) ──▶ inventario-service
 data/remote (RetrofitService)           usuarios-service    :8083  (BD H2)
 data/local (Room, caché)       ──Retrofit──▶ API externa: jsonplaceholder.typicode.com (proveedores)
```
Los datos "reales" viven en los microservicios; Room es una copia local que la UI lee y que se actualiza al sincronizar.

## 4. Endpoints utilizados

### API externa (consumida con Retrofit)
| Método | URL | Uso |
|---|---|---|
| GET | `https://jsonplaceholder.typicode.com/users` | Proveedores ficticios (nombre comercial, correo, teléfono) para la pantalla Reposición |

### Microservicio `inventario-service` (puerto 8081)
| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/productos` | Lista los productos |
| POST | `/api/productos` | Crea un producto |
| PUT | `/api/productos/{id}` | Edita los datos de un producto |
| DELETE | `/api/productos/{id}` | Elimina un producto |
| PUT | `/api/productos/{id}/ubicacion` | Cambia zona, estante y repisa |
| PATCH | `/api/productos/codigo/{codigo}/stock?delta=N` | Suma o resta stock (lo usa `movimientos-service`) |

### Microservicio `movimientos-service` (puerto 8082)
| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/api/movimientos` | Registra un movimiento y actualiza el stock |
| GET | `/api/movimientos` | Historial (50 más recientes) |

### Microservicio `usuarios-service` (puerto 8083)
| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/api/usuarios/login` | Valida usuario y clave |
| GET | `/api/usuarios` | Lista usuarios (sin claves) |
| POST | `/api/usuarios` | Crea un usuario |
| PUT | `/api/usuarios/{id}` | Edita nombre, rol y (opcional) clave |
| DELETE | `/api/usuarios/{id}` | Elimina un usuario |

Reglas: no se puede eliminar ni degradar al último administrador; stock insuficiente responde `409`.

## 5. Pasos para ejecutar

### Requisitos
- JDK 21 (Android Studio: *Settings → Build Tools → Gradle → Gradle JDK = 21*)
- Android Studio con un emulador (se probó con API 37) y IntelliJ IDEA (o Maven) para el backend
- Conexión a internet (descarga de dependencias y API externa de proveedores)

### Backend
1. Abrir cada carpeta de `backend/` como proyecto Maven (`inventario-service`, `movimientos-service`, `usuarios-service`).
2. Ejecutar `InventarioServiceApplication`, `MovimientosServiceApplication` y `UsuariosServiceApplication` (o `mvn spring-boot:run` en cada carpeta).
3. Comprobar en el navegador: `http://localhost:8081/api/productos`, `http://localhost:8082/api/movimientos`, `http://localhost:8083/api/usuarios`.
4. Consola de las bases de datos (H2): `http://localhost:808X/h2-console`, JDBC URL `jdbc:h2:file:./data/<nombre>db;AUTO_SERVER=TRUE`, usuario `sa`, sin clave.

### App móvil
1. Abrir la carpeta del proyecto en Android Studio y esperar el *Gradle Sync*.
2. En el emulador la app accede al PC mediante `10.0.2.2`. Con un celular físico, cambiar las IP en `data/remote/RetrofitInstance.kt` por la IP del PC.
3. Ejecutar la app (▶).
4. Iniciar sesión con **admin / taller2026** (administrador creado automáticamente al iniciar `usuarios-service`).
5. En *Productos*, pulsar **Cargar productos de ejemplo**.

### Pruebas unitarias
Clic derecho en la carpeta `com.example.tallerinventario (test)` → *Run Tests* (o `./gradlew testDebugUnitTest`).
Prueba de interfaz (requiere emulador): carpeta `(androidTest)`.

## 6. APK firmado y llave (.jks)
- APK firmado: `app/release/app-release.apk`  <!-- ajustar a la ruta real -->
- Llave: `keystore/taller-keystore.jks`  <!-- ajustar a la ruta real; el alias se indica en build.gradle.kts -->

| Captura del APK firmado | Captura del .jks |
|---|---|
| ![APK firmado](docs/apk-firmado.png) | ![jks](docs/jks.png) |

## Planificación y control de versiones
- Tablero Trello: https://trello.com/b/0FjpVUso/inventario-taller-gesti%C3%B3n-m%C3%B3vil
- Repositorio: https://github.com/miaravenag/InventarioTaller
