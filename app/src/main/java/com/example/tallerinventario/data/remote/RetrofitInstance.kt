package com.example.tallerinventario.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Singleton con la configuración de Retrofit (una instancia por cada servidor)
object RetrofitInstance {

    // 10.0.2.2 = "localhost" del PC visto desde el EMULADOR.
    // Con un celular físico usa la IP del PC, por ejemplo "http://192.168.1.50:8081/"
    private const val URL_INVENTARIO = "http://10.0.2.2:8081/"
    private const val URL_MOVIMIENTOS = "http://10.0.2.2:8082/"
    private const val URL_USUARIOS = "http://10.0.2.2:8083/"

    // API externa de proveedores (ficticios)
    private const val URL_PROVEEDORES = "https://jsonplaceholder.typicode.com/"

    private fun crear(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val inventarioApi: InventarioApiService by lazy {
        crear(URL_INVENTARIO).create(InventarioApiService::class.java)
    }

    val movimientosApi: MovimientoApiService by lazy {
        crear(URL_MOVIMIENTOS).create(MovimientoApiService::class.java)
    }

    val usuariosApi: UsuarioApiService by lazy {
        crear(URL_USUARIOS).create(UsuarioApiService::class.java)
    }

    val proveedoresApi: ProveedorApiService by lazy {
        crear(URL_PROVEEDORES).create(ProveedorApiService::class.java)
    }
}
