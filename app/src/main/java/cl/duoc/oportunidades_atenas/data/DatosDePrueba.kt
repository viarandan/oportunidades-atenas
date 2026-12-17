package cl.duoc.oportunidades_atenas.data

import cl.duoc.oportunidades_atenas.model.Contacto
import cl.duoc.oportunidades_atenas.model.Organizacion
import cl.duoc.oportunidades_atenas.model.Perfil
import cl.duoc.oportunidades_atenas.model.Usuario

// Llena la base de datos con datos FICTICIOS la primera vez que se usa la app.
// Contraseña de todas las cuentas: 12345678
object DatosDePrueba {

    suspend fun cargarSiEstaVacia(usuarioDao: UsuarioDao, organizacionDao: OrganizacionDao) {
        if (usuarioDao.contar() > 0) return      // ya hay datos: no hacemos nada

        // ---------- Usuarios ----------
        usuarioDao.insertar(
            Usuario(nombre = "Camila Rojas", correo = "camila.rojas@atenas.cl", password = "12345678", perfil = Perfil.SUPERVISOR, zona = "Santiago")
        )
        usuarioDao.insertar(
            Usuario(nombre = "Diego Soto", correo = "diego.soto@atenas.cl", password = "12345678", perfil = Perfil.EJECUTIVO, zona = "Santiago")
        )
        usuarioDao.insertar(
            Usuario(nombre = "Valentina Muñoz", correo = "valentina.munoz@atenas.cl", password = "12345678", perfil = Perfil.EJECUTIVO, zona = "Valparaíso")
        )
        // Más cuentas para probar los perfiles del caso (diagrama de flujo):
        // un segundo supervisor, un ejecutivo de otra zona (para reasignar)
        // y una ejecutiva SIN oportunidades (para ver la lista vacía).
        usuarioDao.insertar(
            Usuario(nombre = "Andrés Morales", correo = "andres.morales@atenas.cl", password = "12345678", perfil = Perfil.SUPERVISOR, zona = "Valparaíso")
        )
        usuarioDao.insertar(
            Usuario(nombre = "Ignacio Vera", correo = "ignacio.vera@atenas.cl", password = "12345678", perfil = Perfil.EJECUTIVO, zona = "Concepción")
        )
        usuarioDao.insertar(
            Usuario(nombre = "Fernanda Castillo", correo = "fernanda.castillo@atenas.cl", password = "12345678", perfil = Perfil.EJECUTIVO, zona = "Santiago")
        )

        // ---------- Organizaciones (nombres ficticios) ----------
        val municipalidad = organizacionDao.insertarOrganizacion(
            Organizacion(nombre = "Municipalidad de Los Aromos", tipo = "Municipalidad", comuna = "Puente Alto", region = "Metropolitana")
        ).toInt()
        val constructora = organizacionDao.insertarOrganizacion(
            Organizacion(nombre = "Constructora Andes Sur", tipo = "Empresa", comuna = "Las Condes", region = "Metropolitana")
        ).toInt()
        val mall = organizacionDao.insertarOrganizacion(
            Organizacion(nombre = "Centro Comercial Plaza Oriente", tipo = "Centro comercial", comuna = "Viña del Mar", region = "Valparaíso")
        ).toInt()
        organizacionDao.insertarOrganizacion(
            Organizacion(nombre = "Expo Pyme Chile", tipo = "Organizador de eventos", comuna = "Santiago", region = "Metropolitana")
        )

        // ---------- Contactos (todos ficticios) ----------
        organizacionDao.insertarContacto(
            Contacto(organizacionId = municipalidad, nombre = "Paula Fernández", cargo = "Encargada de eventos", area = "Eventos", correo = "pfernandez@losaromos.cl", telefono = "+56911111111")
        )
        organizacionDao.insertarContacto(
            Contacto(organizacionId = constructora, nombre = "Rodrigo Pérez", cargo = "Jefe de bienestar", area = "Bienestar", correo = "rperez@andessur.cl", telefono = "+56922222222")
        )
        organizacionDao.insertarContacto(
            Contacto(organizacionId = mall, nombre = "Javiera Torres", cargo = "Coordinadora de marketing", area = "Marketing", correo = "jtorres@plazaoriente.cl", telefono = "+56933333333")
        )

        // Las oportunidades y su historial NO están aquí: los carga el microservicio
        // (DataInitializer del backend) en MySQL. Usan los mismos ids:
        // organizaciones 1 a 4 y usuarios 2 (Diego) y 3 (Valentina).
    }
}
