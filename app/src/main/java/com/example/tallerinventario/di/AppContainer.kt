package com.example.tallerinventario.di

import android.content.Context
import com.example.tallerinventario.data.local.AppDatabase
import com.example.tallerinventario.data.local.CredencialesPreferences
import com.example.tallerinventario.data.remote.RetrofitInstance
import com.example.tallerinventario.data.repository.AuthRepository
import com.example.tallerinventario.data.repository.MovimientoRepository
import com.example.tallerinventario.data.repository.ProductoRepository
import com.example.tallerinventario.data.repository.ProveedorRepository
import com.example.tallerinventario.data.repository.UsuarioRepository

class AppContainer(context: Context) {
    private val database = AppDatabase.getDatabase(context.applicationContext)

    val productoRepository = ProductoRepository(database.productoDao(), RetrofitInstance.inventarioApi)
    val movimientoRepository = MovimientoRepository(RetrofitInstance.movimientosApi)
    val proveedorRepository = ProveedorRepository(RetrofitInstance.proveedoresApi)
    val authRepository = AuthRepository(RetrofitInstance.usuariosApi, CredencialesPreferences(context))
    val usuarioRepository = UsuarioRepository(RetrofitInstance.usuariosApi)
}
