package cl.duoc.oportunidades_atenas.data

import cl.duoc.oportunidades_atenas.model.Contacto
import cl.duoc.oportunidades_atenas.model.Organizacion

// Organizaciones y contactos: siguen en Room (datos locales)
class OrganizacionRepository(private val organizacionDao: OrganizacionDao) {

    suspend fun guardarOrganizacion(organizacion: Organizacion) {
        organizacionDao.insertarOrganizacion(organizacion)
    }

    suspend fun guardarContacto(contacto: Contacto) {
        organizacionDao.insertarContacto(contacto)
    }

    suspend fun obtenerOrganizaciones(): List<Organizacion> {
        return organizacionDao.obtenerOrganizaciones()
    }

    suspend fun obtenerContactos(): List<Contacto> {
        return organizacionDao.obtenerContactos()
    }

    suspend fun existe(nombre: String): Boolean {
        return organizacionDao.contarConNombre(nombre.trim()) > 0
    }
}
