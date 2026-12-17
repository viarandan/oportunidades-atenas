package cl.duoc.oportunidades_atenas.data

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import cl.duoc.oportunidades_atenas.model.Contacto
import cl.duoc.oportunidades_atenas.model.Organizacion

// Organizaciones y sus contactos
@Dao
interface OrganizacionDao {

    @Insert
    suspend fun insertarOrganizacion(organizacion: Organizacion): Long

    @Insert
    suspend fun insertarContacto(contacto: Contacto)

    @Query("SELECT * FROM organizaciones ORDER BY nombre")
    suspend fun obtenerOrganizaciones(): List<Organizacion>

    @Query("SELECT * FROM contactos ORDER BY nombre")
    suspend fun obtenerContactos(): List<Contacto>

    // Para mostrar el nombre de la organización de una oportunidad que viene del microservicio
    @Query("SELECT * FROM organizaciones WHERE id = :id")
    suspend fun obtenerPorId(id: Int): Organizacion?

    // Para mostrar el contacto de una oportunidad que viene del microservicio
    @Query("SELECT * FROM contactos WHERE id = :id")
    suspend fun obtenerContactoPorId(id: Int): Contacto?

    @Query("SELECT COUNT(*) FROM organizaciones WHERE nombre = :nombre")
    suspend fun contarConNombre(nombre: String): Int
}
