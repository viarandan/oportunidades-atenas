package cl.duoc.oportunidades_atenas.data

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import cl.duoc.oportunidades_atenas.model.Contacto
import cl.duoc.oportunidades_atenas.model.Organizacion
import cl.duoc.oportunidades_atenas.model.Usuario

// Room guarda lo LOCAL: usuarios (login), organizaciones y contactos.
// Las oportunidades y los seguimientos ahora están en el microservicio (Spring Boot + MySQL).
@Database(
    entities = [
        Usuario::class,
        Organizacion::class,
        Contacto::class
    ],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun organizacionDao(): OrganizacionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {

            return INSTANCE ?: synchronized(this) {

                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "oportunidades_atenas.db"   // nombre nuevo: la base cambió (ya no tiene oportunidades ni seguimientos)
                )
                    .build()
                    .also {
                        INSTANCE = it
                    }
            }
        }
    }
}
