package cl.duoc.oportunidades_atenas.data

import cl.duoc.oportunidades_atenas.model.Perfil
import cl.duoc.oportunidades_atenas.model.Usuario

// Guarda en memoria quién inició sesión y qué eligió en la pantalla anterior.
object Sesion {

    var usuario: Usuario? = null

    // La oportunidad que el usuario tocó (0 = nueva)
    var oportunidadSeleccionada: Int = 0

    // Texto del último QR escaneado (se usa como fuente de una oportunidad nueva)
    var qrLeido: String = ""

    fun idUsuario(): Int = usuario?.id ?: 0

    fun esSupervisor(): Boolean = usuario?.perfil == Perfil.SUPERVISOR

    fun cerrar() {
        usuario = null
        oportunidadSeleccionada = 0
        qrLeido = ""
    }
}
