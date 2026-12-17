package cl.duoc.oportunidades_atenas.fakes

import cl.duoc.oportunidades_atenas.data.OrganizacionDao
import cl.duoc.oportunidades_atenas.model.Contacto
import cl.duoc.oportunidades_atenas.model.Organizacion

// "Room falso" de organizaciones y contactos
class FakeOrganizacionDao : OrganizacionDao {

    val organizaciones = mutableListOf<Organizacion>()
    val contactos = mutableListOf<Contacto>()
    var fallar = false          // true = simula que la base de datos falla al guardar

    override suspend fun insertarOrganizacion(organizacion: Organizacion): Long {
        if (fallar) throw IllegalStateException("Base de datos no disponible")
        val nueva = organizacion.copy(id = organizaciones.size + 1)
        organizaciones.add(nueva)
        return nueva.id.toLong()
    }

    override suspend fun insertarContacto(contacto: Contacto) {
        if (fallar) throw IllegalStateException("Base de datos no disponible")
        contactos.add(contacto.copy(id = contactos.size + 1))
    }

    override suspend fun obtenerOrganizaciones(): List<Organizacion> {
        return organizaciones.sortedBy { it.nombre }
    }

    override suspend fun obtenerContactos(): List<Contacto> {
        return contactos.sortedBy { it.nombre }
    }

    override suspend fun obtenerPorId(id: Int): Organizacion? {
        return organizaciones.find { it.id == id }
    }

    override suspend fun obtenerContactoPorId(id: Int): Contacto? {
        return contactos.find { it.id == id }
    }

    override suspend fun contarConNombre(nombre: String): Int {
        return organizaciones.count { it.nombre == nombre }
    }
}
