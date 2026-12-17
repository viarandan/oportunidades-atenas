package cl.duoc.oportunidades_atenas.data

import cl.duoc.oportunidades_atenas.model.Usuario

// Usuarios y login: siguen en Room (datos locales)
class UsuarioRepository(
    private val usuarioDao: UsuarioDao,
    private val organizacionDao: OrganizacionDao
) {

    // La primera vez se cargan los usuarios, organizaciones y contactos ficticios
    suspend fun prepararDatos() {
        DatosDePrueba.cargarSiEstaVacia(usuarioDao, organizacionDao)
    }

    suspend fun buscarPorCorreo(correo: String): Usuario? {
        return usuarioDao.buscarPorCorreo(correo.trim().lowercase())
    }

    suspend fun obtenerEjecutivos(): List<Usuario> {
        return usuarioDao.obtenerEjecutivos()
    }
}
