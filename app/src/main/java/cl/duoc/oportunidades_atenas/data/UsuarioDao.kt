package cl.duoc.oportunidades_atenas.data

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import cl.duoc.oportunidades_atenas.model.Usuario

@Dao
interface UsuarioDao {

    @Insert
    suspend fun insertar(usuario: Usuario): Long

    @Query("SELECT * FROM usuarios WHERE correo = :correo")
    suspend fun buscarPorCorreo(correo: String): Usuario?

    // Para que el supervisor asigne un responsable
    @Query("SELECT * FROM usuarios WHERE perfil = 'EJECUTIVO' ORDER BY nombre")
    suspend fun obtenerEjecutivos(): List<Usuario>

    // Para mostrar el nombre del responsable o de quién registró una acción
    @Query("SELECT * FROM usuarios WHERE id = :id")
    suspend fun obtenerPorId(id: Int): Usuario?

    @Query("SELECT COUNT(*) FROM usuarios")
    suspend fun contar(): Int
}
