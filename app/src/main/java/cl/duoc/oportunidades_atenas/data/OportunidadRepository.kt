package cl.duoc.oportunidades_atenas.data

import cl.duoc.oportunidades_atenas.data.remote.OportunidadApi
import cl.duoc.oportunidades_atenas.data.remote.SeguimientoApi
import cl.duoc.oportunidades_atenas.data.remote.comprobarRespuesta
import cl.duoc.oportunidades_atenas.model.EstadoRequest
import cl.duoc.oportunidades_atenas.model.Oportunidad
import cl.duoc.oportunidades_atenas.model.OportunidadConNombres
import cl.duoc.oportunidades_atenas.model.ResultadoRequest
import cl.duoc.oportunidades_atenas.model.Seguimiento
import cl.duoc.oportunidades_atenas.model.SeguimientoConUsuario

// Oportunidades y su historial: se leen y se guardan en el MICROSERVICIO (api).
// Los nombres de la organización y de los usuarios se buscan en ROOM (los DAO).
class OportunidadRepository(
    private val api: OportunidadApi,
    private val seguimientoApi: SeguimientoApi,
    private val usuarioDao: UsuarioDao,
    private val organizacionDao: OrganizacionDao
) {

    // ---------- Leer ----------

    // Supervisor: todas las oportunidades del equipo
    suspend fun obtenerTodas(): List<OportunidadConNombres> {
        return api.listar(null).map { conNombres(it) }
    }

    // Ejecutivo: solo las que tiene asignadas
    suspend fun obtenerDeResponsable(usuarioId: Int): List<OportunidadConNombres> {
        return api.listar(usuarioId).map { conNombres(it) }
    }

    suspend fun obtenerPorId(id: Int): OportunidadConNombres {
        return conNombres(api.buscar(id))
    }

    // Historial: acciones y cambios de estado, del más nuevo al más antiguo
    suspend fun obtenerSeguimientos(oportunidadId: Int): List<SeguimientoConUsuario> {
        return seguimientoApi.listar(oportunidadId).map {
            SeguimientoConUsuario(it, nombreUsuario(it.usuarioId))
        }
    }

    // ---------- Guardar (POST / PUT / DELETE) ----------

    // id = 0 -> POST (crear). Otro id -> PUT (actualizar).
    suspend fun guardar(oportunidad: Oportunidad) {
        val respuesta = if (oportunidad.id == 0) {
            api.crear(oportunidad)
        } else {
            api.actualizar(oportunidad.id, oportunidad)
        }
        comprobarRespuesta(respuesta)
    }

    // El servidor cambia el estado y lo deja en el historial
    suspend fun cambiarEstado(oportunidadId: Int, estadoNuevo: String, usuarioId: Int) {
        comprobarRespuesta(api.cambiarEstado(oportunidadId, EstadoRequest(estadoNuevo, usuarioId)))
    }

    // El servidor guarda la acción y la fecha de la próxima acción en la oportunidad
    suspend fun registrarSeguimiento(seguimiento: Seguimiento) {
        comprobarRespuesta(seguimientoApi.crear(seguimiento))
    }

    // Cierra una participación confirmada con su resultado (también queda en el historial)
    suspend fun registrarResultado(oportunidadId: Int, datos: ResultadoRequest) {
        comprobarRespuesta(api.registrarResultado(oportunidadId, datos))
    }

    suspend fun eliminar(id: Int) {
        comprobarRespuesta(api.eliminar(id))
    }

    // ---------- Ayudantes: nombres desde Room ----------

    private suspend fun conNombres(oportunidad: Oportunidad): OportunidadConNombres {
        val organizacion = organizacionDao.obtenerPorId(oportunidad.organizacionId)?.nombre ?: "Organización"
        val contacto = if (oportunidad.contactoId == 0) null else organizacionDao.obtenerContactoPorId(oportunidad.contactoId)
        return OportunidadConNombres(oportunidad, organizacion, nombreUsuario(oportunidad.responsableId), contacto)
    }

    private suspend fun nombreUsuario(usuarioId: Int): String {
        return usuarioDao.obtenerPorId(usuarioId)?.nombre ?: "Usuario"
    }
}
