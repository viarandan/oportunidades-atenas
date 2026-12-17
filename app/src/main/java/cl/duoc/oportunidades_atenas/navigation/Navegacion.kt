package cl.duoc.oportunidades_atenas.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cl.duoc.oportunidades_atenas.data.Sesion
import cl.duoc.oportunidades_atenas.ui.componentes.SinAcceso
import cl.duoc.oportunidades_atenas.ui.detalle.DetalleScreen
import cl.duoc.oportunidades_atenas.ui.formcontacto.FormContactoScreen
import cl.duoc.oportunidades_atenas.ui.formoportunidad.FormOportunidadScreen
import cl.duoc.oportunidades_atenas.ui.formorganizacion.FormOrganizacionScreen
import cl.duoc.oportunidades_atenas.ui.inicio.InicioScreen
import cl.duoc.oportunidades_atenas.ui.login.LoginScreen
import cl.duoc.oportunidades_atenas.ui.oportunidades.OportunidadesScreen
import cl.duoc.oportunidades_atenas.ui.organizaciones.OrganizacionesScreen
import cl.duoc.oportunidades_atenas.ui.qr.QrScannerScreen
import cl.duoc.oportunidades_atenas.ui.resultado.ResultadoScreen
import cl.duoc.oportunidades_atenas.ui.seguimiento.SeguimientoScreen

@Composable
fun Navegacion() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Rutas.LOGIN
    ) {
        composable(Rutas.LOGIN) {
            LoginScreen(onIngreso = { navController.navigate(Rutas.INICIO) })
        }

        // Control de acceso: sin sesión iniciada no se ve ninguna pantalla interna.
        // Lo que cada perfil puede hacer se controla en los ViewModel (Sesion.esSupervisor()).
        composable(Rutas.INICIO) {
            // remember: al cerrar sesión no aparece "Sin acceso" durante la animación de salida
            val conSesion = remember { Sesion.usuario != null }
            if (conSesion) {
                InicioScreen(
                    onNuevaOportunidad = {
                        Sesion.oportunidadSeleccionada = 0          // 0 = nueva
                        navController.navigate(Rutas.FORM_OPORTUNIDAD)
                    },
                    onVerOportunidades = { navController.navigate(Rutas.OPORTUNIDADES) },
                    onAbrirOportunidad = { navController.navigate(Rutas.DETALLE) },
                    onOrganizaciones = { navController.navigate(Rutas.ORGANIZACIONES) },
                    onEscanearQr = { navController.navigate(Rutas.ESCANEAR_QR) },
                    onCerrarSesion = { navController.popBackStack() }   // vuelve al login
                )
            } else {
                SinAcceso()
            }
        }

        composable(Rutas.OPORTUNIDADES) {
            if (Sesion.usuario != null) {
                OportunidadesScreen(
                    onVolver = { navController.popBackStack() },
                    onNueva = { navController.navigate(Rutas.FORM_OPORTUNIDAD) },
                    onAbrir = { navController.navigate(Rutas.DETALLE) }
                )
            } else {
                SinAcceso()
            }
        }

        composable(Rutas.FORM_OPORTUNIDAD) {
            if (Sesion.usuario != null) {
                FormOportunidadScreen(onVolver = { navController.popBackStack() })
            } else {
                SinAcceso()
            }
        }

        composable(Rutas.DETALLE) {
            if (Sesion.usuario != null) {
                DetalleScreen(
                    onVolver = { navController.popBackStack() },
                    onEditar = { navController.navigate(Rutas.FORM_OPORTUNIDAD) },
                    onNuevoSeguimiento = { navController.navigate(Rutas.SEGUIMIENTO) },
                    onRegistrarResultado = { navController.navigate(Rutas.RESULTADO) }
                )
            } else {
                SinAcceso()
            }
        }

        composable(Rutas.SEGUIMIENTO) {
            if (Sesion.usuario != null) {
                SeguimientoScreen(onVolver = { navController.popBackStack() })
            } else {
                SinAcceso()
            }
        }

        composable(Rutas.RESULTADO) {
            if (Sesion.usuario != null) {
                ResultadoScreen(onVolver = { navController.popBackStack() })
            } else {
                SinAcceso()
            }
        }

        composable(Rutas.ORGANIZACIONES) {
            if (Sesion.usuario != null) {
                OrganizacionesScreen(
                    onVolver = { navController.popBackStack() },
                    onNuevaOrganizacion = { navController.navigate(Rutas.FORM_ORGANIZACION) },
                    onNuevoContacto = { navController.navigate(Rutas.FORM_CONTACTO) }
                )
            } else {
                SinAcceso()
            }
        }

        composable(Rutas.FORM_ORGANIZACION) {
            if (Sesion.usuario != null) {
                FormOrganizacionScreen(onVolver = { navController.popBackStack() })
            } else {
                SinAcceso()
            }
        }

        composable(Rutas.FORM_CONTACTO) {
            if (Sesion.usuario != null) {
                FormContactoScreen(onVolver = { navController.popBackStack() })
            } else {
                SinAcceso()
            }
        }

        composable(Rutas.ESCANEAR_QR) {
            if (Sesion.usuario != null) {
                QrScannerScreen(
                    onVolver = { navController.popBackStack() },
                    onCrearOportunidad = { navController.navigate(Rutas.FORM_OPORTUNIDAD) }
                )
            } else {
                SinAcceso()
            }
        }
    }
}
