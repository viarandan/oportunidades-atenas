package cl.duoc.oportunidades_atenas.model

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

// Contacto corporativo FICTICIO de una organización.
// organizacionId es CLAVE FORÁNEA: si se borra la organización, se borran sus contactos.
@Entity(
    tableName = "contactos",
    foreignKeys = [
        ForeignKey(entity = Organizacion::class, parentColumns = ["id"], childColumns = ["organizacionId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("organizacionId")]
)
data class Contacto(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val organizacionId: Int,
    val nombre: String,
    val cargo: String,
    val area: String,        // AreaContacto
    val correo: String,
    val telefono: String
)
