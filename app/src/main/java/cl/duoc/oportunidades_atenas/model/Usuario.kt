package cl.duoc.oportunidades_atenas.model

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

// Usuario ficticio: ejecutivo o supervisor comercial. NUNCA datos reales.
@Entity(
    tableName = "usuarios",
    indices = [Index(value = ["correo"], unique = true)]
)
data class Usuario(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val correo: String,
    val password: String,
    val perfil: String,      // Perfil.EJECUTIVO o Perfil.SUPERVISOR
    val zona: String         // zona o sucursal, ej: "Santiago"
)
