package cl.duoc.oportunidades_atenas.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.oportunidades_atenas.data.Dependencias
import cl.duoc.oportunidades_atenas.data.Sesion
import cl.duoc.oportunidades_atenas.data.UsuarioRepository
import cl.duoc.oportunidades_atenas.util.validarCorreo
import cl.duoc.oportunidades_atenas.util.validarPassword
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// El login sigue siendo LOCAL (Room): usuarios ficticios en el teléfono.
// El repositorio llega por parámetro (con valor por defecto) para poder probarlo con datos falsos.
class LoginViewModel(
    private val repository: UsuarioRepository = Dependencias.usuarioRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun cambiarCorreo(nuevoCorreo: String) {
        _uiState.update { estadoActual ->
            estadoActual.copy(correo = nuevoCorreo, errorCorreo = false, mensajeError = "")
        }
    }

    fun cambiarPassword(nuevoPassword: String) {
        _uiState.update { estadoActual ->
            estadoActual.copy(password = nuevoPassword, errorPassword = false, mensajeError = "")
        }
    }

    // Botón de ayuda: rellena con una cuenta ficticia
    fun usarCuentaDePrueba(correo: String) {
        _uiState.value = LoginUiState(correo = correo, password = "12345678")
    }

    // Acción del formulario. onIngreso = qué hacer cuando el login es correcto.
    fun ingresar(onIngreso: () -> Unit) {
        val estado = _uiState.value
        val errorCorreo = !validarCorreo(estado.correo)
        val errorPassword = !validarPassword(estado.password)

        _uiState.update { estadoActual ->
            estadoActual.copy(errorCorreo = errorCorreo, errorPassword = errorPassword)
        }

        val formularioValido = !errorCorreo && !errorPassword
        if (!formularioValido) return

        viewModelScope.launch {
            // try / catch: si la base de datos falla, se muestra un mensaje en vez de cerrarse la app
            try {
                // La primera vez se cargan los datos ficticios
                repository.prepararDatos()

                val usuario = repository.buscarPorCorreo(estado.correo)
                if (usuario == null || usuario.password != estado.password) {
                    _uiState.update { it.copy(mensajeError = "Correo o contraseña incorrectos") }
                } else {
                    Sesion.usuario = usuario
                    _uiState.value = LoginUiState()       // limpiamos el formulario
                    onIngreso()   // los dos perfiles entran al mismo inicio
                }
            } catch (e: Exception) {
                e.printStackTrace()   // el detalle del error queda en el Logcat
                _uiState.update { it.copy(mensajeError = "No se pudo iniciar sesión. Intenta nuevamente.") }
            }
        }
    }
}
