package cl.duoc.oportunidades_atenas.model

import androidx.room3.Entity
import androidx.room3.PrimaryKey

// Organización ficticia que realiza eventos (empresa, municipalidad, etc.)
@Entity(tableName = "organizaciones")
data class Organizacion(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val tipo: String,        // TipoOrganizacion
    val comuna: String,
    val region: String
)
