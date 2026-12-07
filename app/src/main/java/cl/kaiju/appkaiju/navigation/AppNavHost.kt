package cl.kaiju.appkaiju.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import cl.kaiju.appkaiju.di.AppContainer
import cl.kaiju.appkaiju.ui.screen.Usuarios.PantallaGestionUsuarios
import cl.kaiju.appkaiju.ui.screen.alertas.PantallaAlertas
import cl.kaiju.appkaiju.ui.screen.catalogo.PantallaCatalogo
import cl.kaiju.appkaiju.ui.screen.formulario.PantallaFormularioProducto
import cl.kaiju.appkaiju.ui.screen.inventario.PantallaDetalleProducto
import cl.kaiju.appkaiju.ui.screen.inventario.PantallaInventario
import cl.kaiju.appkaiju.ui.screen.login.PantallaLogin
import cl.kaiju.appkaiju.ui.screen.movimientos.PantallaMovimiento
import cl.kaiju.appkaiju.ui.screen.pokedex.PantallaPokedex
import cl.kaiju.appkaiju.viewmodel.alertas.AlertasViewModel
import cl.kaiju.appkaiju.viewmodel.catalogo.CatalogoViewModel
import cl.kaiju.appkaiju.viewmodel.detalle.DetalleProductoViewModel
import cl.kaiju.appkaiju.viewmodel.formulario.FormularioProductoViewModel
import cl.kaiju.appkaiju.viewmodel.kaijuFactory
import cl.kaiju.appkaiju.viewmodel.login.LoginViewModel
import cl.kaiju.appkaiju.viewmodel.movimiento.MovimientoViewModel
import cl.kaiju.appkaiju.viewmodel.pokedex.PokedexViewModel
import cl.kaiju.appkaiju.viewmodel.usuarios.UsuariosViewModel

@Composable
fun AppNavHost() {
    val context = LocalContext.current.applicationContext
    val container = remember { AppContainer(context) }

    val navController = rememberNavController()

    // El login vive a nivel de la actividad porque el rol decide qué rutas se pueden abrir.
    // Los demás ViewModels se crean dentro de cada pantalla (uno por pantalla).
    val loginViewModel: LoginViewModel = viewModel(
        factory = kaijuFactory { LoginViewModel(container.usuarioRepository) }
    )
    val estadoLogin by loginViewModel.estado.collectAsState()
    val rol = estadoLogin.usuarioAutenticado?.rol

    val irALogin: () -> Unit = {
        if (navController.currentDestination?.route != Rutas.Login.ruta) {
            navController.navigate(Rutas.Login.ruta) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    val cerrarSesion: () -> Unit = {
        loginViewModel.cerrarSesion()
        irALogin()
    }

    val navegarEnBarra: (String) -> Unit = { destino ->
        rol?.let { rolActual ->
            navController.navigate(destino) {
                popUpTo(Destinos.rutaInicio(rolActual))
                launchSingleTop = true
            }
        }
    }

    val irADetalle: (String) -> Unit = { sku ->
        navController.navigate(Rutas.DetalleProducto.crearRuta(sku))
    }

    NavHost(
        navController = navController,
        startDestination = Rutas.Login.ruta,
        enterTransition = { slideInHorizontally(initialOffsetX = { 700 }) + fadeIn() },
        exitTransition = { slideOutHorizontally(targetOffsetX = { -700 }) + fadeOut() },
        popEnterTransition = { slideInHorizontally(initialOffsetX = { -700 }) + fadeIn() },
        popExitTransition = { slideOutHorizontally(targetOffsetX = { 700 }) + fadeOut() }
    ) {
        composable(Rutas.Login.ruta) {
            PantallaLogin(
                loginViewModel = loginViewModel,
                onLoginExitoso = {
                    val rolLogueado = loginViewModel.estado.value.usuarioAutenticado?.rol
                    if (rolLogueado != null) {
                        navController.navigate(Destinos.rutaInicio(rolLogueado)) {
                            popUpTo(Rutas.Login.ruta) { inclusive = true }
                        }
                    }
                },
                onIngresarComoInvitado = { navController.navigate(Rutas.Catalogo.ruta) },
                onAbrirPokedex = { navController.navigate(Rutas.Pokedex.ruta) } // Easter Egg
            )
        }

        composable(Rutas.Catalogo.ruta) {
            val vm: CatalogoViewModel = viewModel(
                factory = kaijuFactory { CatalogoViewModel(container.inventarioRepository) }
            )
            PantallaCatalogo(
                viewModel = vm,
                onVolver = cerrarSesion,
                onIrADetalle = irADetalle
            )
        }

        composable(Rutas.Inventario.ruta) {
            RutaProtegida(rol, Rutas.Inventario.ruta, irALogin) { rolActual ->
                val vm: CatalogoViewModel = viewModel(
                    factory = kaijuFactory { CatalogoViewModel(container.inventarioRepository) }
                )
                PantallaInventario(
                    rol = rolActual,
                    viewModel = vm,
                    onNavegar = navegarEnBarra,
                    onCerrarSesion = cerrarSesion,
                    onIrAFormulario = { navController.navigate(Rutas.FormularioProducto.crearRuta()) },
                    onIrADetalle = irADetalle,
                    onIrAMovimiento = { navController.navigate(Rutas.Movimiento.crearRuta()) }
                )
            }
        }

        composable(Rutas.Alertas.ruta) {
            RutaProtegida(rol, Rutas.Alertas.ruta, irALogin) { rolActual ->
                val vm: AlertasViewModel = viewModel(
                    factory = kaijuFactory { AlertasViewModel(container.inventarioRepository) }
                )
                PantallaAlertas(
                    rol = rolActual,
                    viewModel = vm,
                    onNavegar = navegarEnBarra,
                    onCerrarSesion = cerrarSesion,
                    onSeleccionarAlerta = irADetalle
                )
            }
        }

        composable(
            route = Rutas.FormularioProducto.ruta,
            arguments = listOf(
                navArgument("sku") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { entry ->
            val sku = entry.arguments?.getString("sku")
            RutaProtegida(rol, Rutas.FormularioProducto.ruta, irALogin) {
                val vm: FormularioProductoViewModel = viewModel(
                    factory = kaijuFactory {
                        FormularioProductoViewModel(sku, container.inventarioRepository)
                    }
                )
                PantallaFormularioProducto(
                    viewModel = vm,
                    onVolver = { navController.popBackStack() },
                    onGuardarExitoso = { navController.popBackStack() }
                )
            }
        }

        composable(
            route = Rutas.DetalleProducto.ruta,
            arguments = listOf(navArgument("sku") { type = NavType.StringType })
        ) { entry ->
            val sku = entry.arguments?.getString("sku").orEmpty()
            val rolActual = rol
            if (rolActual == null) {
                LaunchedEffect(Unit) { irALogin() }
            } else {
                val vm: DetalleProductoViewModel = viewModel(
                    factory = kaijuFactory {
                        DetalleProductoViewModel(sku, container.inventarioRepository)
                    }
                )
                PantallaDetalleProducto(
                    rol = rolActual,
                    viewModel = vm,
                    onVolver = { navController.popBackStack() },
                    onEditar = { navController.navigate(Rutas.FormularioProducto.crearRuta(it)) },
                    onIrAMovimiento = { navController.navigate(Rutas.Movimiento.crearRuta(it)) }
                )
            }
        }

        composable(
            route = Rutas.Movimiento.ruta,
            arguments = listOf(
                navArgument("sku") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { entry ->
            val sku = entry.arguments?.getString("sku").orEmpty()
            RutaProtegida(rol, Rutas.Movimiento.ruta, irALogin) {
                val vm: MovimientoViewModel = viewModel(
                    factory = kaijuFactory {
                        MovimientoViewModel(sku, container.inventarioRepository)
                    }
                )
                PantallaMovimiento(
                    viewModel = vm,
                    onVolver = { navController.popBackStack() },
                    onMovimientoRegistrado = { navController.popBackStack() }
                )
            }
        }

        composable(Rutas.GestionUsuarios.ruta) {
            RutaProtegida(rol, Rutas.GestionUsuarios.ruta, irALogin) { rolActual ->
                val vm: UsuariosViewModel = viewModel(
                    factory = kaijuFactory { UsuariosViewModel(container.usuarioRepository) }
                )
                PantallaGestionUsuarios(
                    rol = rolActual,
                    viewModel = vm,
                    onNavegar = navegarEnBarra,
                    onCerrarSesion = cerrarSesion
                )
            }
        }

        // 🥚 Pokédex (Easter Egg, API externa)
        composable(Rutas.Pokedex.ruta) {
            val vm: PokedexViewModel = viewModel(
                factory = kaijuFactory { PokedexViewModel(container.pokemonRepository) }
            )
            PantallaPokedex(
                onVolver = { navController.popBackStack() },
                viewModel = vm
            )
        }
    }
}
