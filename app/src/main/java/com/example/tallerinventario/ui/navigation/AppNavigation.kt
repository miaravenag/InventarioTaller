package com.example.tallerinventario.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.tallerinventario.di.AppContainer
import com.example.tallerinventario.di.AppViewModelFactory
import com.example.tallerinventario.model.Rol
import com.example.tallerinventario.ui.login.LoginScreen
import com.example.tallerinventario.ui.login.LoginViewModel
import com.example.tallerinventario.ui.menu.MenuScreen
import com.example.tallerinventario.ui.movimiento.MovimientoViewModel
import com.example.tallerinventario.ui.movimiento.MovimientosScreen
import com.example.tallerinventario.ui.reposicion.ReposicionScreen
import com.example.tallerinventario.ui.reposicion.ReposicionViewModel
import com.example.tallerinventario.ui.ubicacion.UbicacionScreen
import com.example.tallerinventario.ui.producto.ListaProductosScreen
import com.example.tallerinventario.ui.producto.ProductoFormScreen
import com.example.tallerinventario.ui.producto.ProductoViewModel
import com.example.tallerinventario.ui.qr.QrScannerScreen
import com.example.tallerinventario.ui.qr.QrViewModel
import com.example.tallerinventario.ui.usuario.UsuariosScreen
import com.example.tallerinventario.ui.usuario.UsuariosViewModel

object Rutas {
    const val LOGIN = "login"
    const val MENU = "menu"
    const val LISTA = "lista_productos"
    const val FORM = "producto_form"
    const val QR = "qr_scanner"
    const val MOVIMIENTOS = "movimientos"
    const val UBICACION = "ubicacion"
    const val REPOSICION = "reposicion"
    const val USUARIOS = "usuarios"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    // Raíz de composición: aquí se arma Room + repositorios y se entregan a los ViewModels
    val context = LocalContext.current.applicationContext
    val factory = remember { AppViewModelFactory(AppContainer(context)) }

    // ViewModels creados una sola vez y compartidos entre las pantallas
    val loginViewModel: LoginViewModel = viewModel(factory = factory)
    val productoViewModel: ProductoViewModel = viewModel(factory = factory)
    val qrViewModel: QrViewModel = viewModel(factory = factory)
    val movimientoViewModel: MovimientoViewModel = viewModel(factory = factory)
    val reposicionViewModel: ReposicionViewModel = viewModel(factory = factory)
    val usuariosViewModel: UsuariosViewModel = viewModel(factory = factory)

    // Sesión actual (quién inició sesión y con qué rol)
    val loginEstado by loginViewModel.estado.collectAsState()

    NavHost(navController = navController, startDestination = Rutas.LOGIN) {

        composable(Rutas.LOGIN) {
            LoginScreen(
                viewModel = loginViewModel,
                onLoginExitoso = {
                    navController.navigate(Rutas.MENU) {
                        popUpTo(Rutas.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Rutas.MENU) {
            MenuScreen(
                viewModel = productoViewModel,
                nombreUsuario = loginEstado.usuarioActual?.nombre ?: "",
                esAdmin = loginEstado.usuarioActual?.rol == Rol.ADMIN,
                onProductos = {
                    productoViewModel.sincronizar()
                    navController.navigate(Rutas.LISTA)
                },
                onMovimientos = {
                    movimientoViewModel.cargarHistorial()
                    navController.navigate(Rutas.MOVIMIENTOS)
                },
                onUbicacion = {
                    productoViewModel.sincronizar()
                    navController.navigate(Rutas.UBICACION)
                },
                onReposicion = {
                    productoViewModel.sincronizar()
                    reposicionViewModel.cargarProveedores()
                    navController.navigate(Rutas.REPOSICION)
                },
                onUsuarios = {
                    usuariosViewModel.cargar()
                    navController.navigate(Rutas.USUARIOS)
                },
                onEscanearQr = {
                    qrViewModel.reiniciar()
                    navController.navigate(Rutas.QR)
                },
                onCerrarSesion = {
                    loginViewModel.reiniciar()
                    navController.navigate(Rutas.LOGIN) {
                        popUpTo(Rutas.MENU) { inclusive = true }
                    }
                }
            )
        }

        composable(Rutas.LISTA) {
            ListaProductosScreen(
                viewModel = productoViewModel,
                onAgregar = {
                    productoViewModel.iniciarFormulario()
                    navController.navigate(Rutas.FORM)
                },
                onEditar = { id ->
                    productoViewModel.iniciarFormulario(id = id)
                    navController.navigate(Rutas.FORM)
                },
                onEscanearQr = {
                    qrViewModel.reiniciar()
                    navController.navigate(Rutas.QR)
                },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Rutas.MOVIMIENTOS) {
            MovimientosScreen(
                viewModel = movimientoViewModel,
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Rutas.UBICACION) {
            UbicacionScreen(
                viewModel = productoViewModel,
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Rutas.REPOSICION) {
            ReposicionScreen(
                viewModel = reposicionViewModel,
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Rutas.USUARIOS) {
            UsuariosScreen(
                viewModel = usuariosViewModel,
                usuarioActual = loginEstado.usuarioActual,
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Rutas.FORM) {
            ProductoFormScreen(
                viewModel = productoViewModel,
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Rutas.QR) {
            QrScannerScreen(
                viewModel = qrViewModel,
                onVolver = { navController.popBackStack() },
                onEditar = { id ->
                    productoViewModel.iniciarFormulario(id = id)
                    navController.navigate(Rutas.FORM)
                },
                onRegistrar = { codigo ->
                    productoViewModel.iniciarFormulario(codigo = codigo)
                    navController.navigate(Rutas.FORM)
                }
            )
        }
    }
}
