package cl.duoc.oportunidades_atenas.fakes

import cl.duoc.oportunidades_atenas.data.DatosDePrueba
import cl.duoc.oportunidades_atenas.data.FeriadosRepository
import cl.duoc.oportunidades_atenas.data.OportunidadRepository
import cl.duoc.oportunidades_atenas.data.OrganizacionRepository
import cl.duoc.oportunidades_atenas.data.Sesion
import cl.duoc.oportunidades_atenas.data.UsuarioRepository
import cl.duoc.oportunidades_atenas.model.EstadoOportunidad
import cl.duoc.oportunidades_atenas.model.Oportunidad
import cl.duoc.oportunidades_atenas.model.Seguimiento
import kotlinx.coroutines.runBlocking

// Arma todo lo que necesita una prueba (ARRANGE):
//  - Room falso con los MISMOS datos de DatosDePrueba
//    (usuarios: Camila=1 sup., Diego=2, Valentina=3, Andrés=4 sup., Ignacio=5, Fernanda=6;
//     organizaciones: 1 Los Aromos, 2 Andes Sur, 3 Plaza Oriente, 4 Expo Pyme)
//    (contactos: 1 Paula de Los Aromos, 2 Rodrigo de Andes Sur, 3 Javiera de Plaza Oriente)
//  - Microservicio falso con las 4 oportunidades y 2 seguimientos del DataInitializer del backend
//  - Los repositorios reales, conectados a esos datos falsos
class Escenario {

    val usuarioDao = FakeUsuarioDao()
    val organizacionDao = FakeOrganizacionDao()

    init {
        runBlocking { DatosDePrueba.cargarSiEstaVacia(usuarioDao, organizacionDao) }
    }

    val seguimientoApi = FakeSeguimientoApi(seguimientosIniciales())
    val oportunidadApi = FakeOportunidadApi(oportunidadesIniciales(), seguimientoApi)
    val feriadosApi = FakeFeriadosApi()

    val usuarioRepository = UsuarioRepository(usuarioDao, organizacionDao)
    val organizacionRepository = OrganizacionRepository(organizacionDao)
    val oportunidadRepository = OportunidadRepository(oportunidadApi, seguimientoApi, usuarioDao, organizacionDao)
    val feriadosRepository = FeriadosRepository(feriadosApi)

    fun usuario(id: Int) = usuarioDao.usuarios.first { it.id == id }

    // Inicia sesión como ese usuario y elige una oportunidad (como haría la pantalla anterior)
    fun entrarComo(usuarioId: Int, oportunidad: Int = 0) {
        Sesion.usuario = usuario(usuarioId)
        Sesion.oportunidadSeleccionada = oportunidad
    }

    // Simula que el servidor se apaga
    fun apagarServidor() {
        oportunidadApi.sinConexion = true
        seguimientoApi.sinConexion = true
    }

    companion object {
        const val CAMILA = 1        // supervisora
        const val DIEGO = 2         // ejecutivo con 2 oportunidades
        const val VALENTINA = 3     // ejecutiva con 2 oportunidades
        const val ANDRES = 4        // supervisor
        const val FERNANDA = 6      // ejecutiva sin oportunidades

        // Oportunidades: 1 Feria (Diego, Propuesta enviada), 2 Jornada (Diego, Contacto pendiente),
        // 3 Aniversario (Valentina, Confirmada), 4 Expo Pyme (Valentina, Identificada)
        const val FERIA = 1
        const val JORNADA = 2
        const val ANIVERSARIO = 3
        const val EXPO = 4

        fun oportunidadesIniciales() = listOf(
            Oportunidad(
                id = FERIA, nombre = "Feria de beneficios vecinales", tipo = "Actividad municipal",
                descripcion = "Feria anual con stands de servicios para vecinos.", organizacionId = 1, responsableId = DIEGO,
                prioridad = "Alta", estado = EstadoOportunidad.PROPUESTA_ENVIADA, fechaDeteccion = "01/10/2026",
                fechaEvento = "24/10/2026", horario = "10:00 a 18:00", comuna = "Puente Alto", region = "Metropolitana",
                publicoEsperado = 3000, condiciones = "Stand de 3x3 m.", contactoId = 1, fechaProximaAccion = "18/10/2026",
                fechaActualizacion = "10/10/2026"
            ),
            Oportunidad(
                id = JORNADA, nombre = "Jornada de bienestar Andes Sur", tipo = "Jornada de beneficios",
                descripcion = "Jornada para trabajadores y sus familias.", organizacionId = 2, responsableId = DIEGO,
                prioridad = "Media", estado = EstadoOportunidad.CONTACTO_PENDIENTE, fechaDeteccion = "12/10/2026",
                fechaEvento = "13/11/2026", horario = "09:00 a 14:00", comuna = "Las Condes", region = "Metropolitana",
                publicoEsperado = 400, contactoId = 2, costoReferencial = 80000, fechaActualizacion = "12/10/2026"
            ),
            Oportunidad(
                id = ANIVERSARIO, nombre = "Aniversario Plaza Oriente", tipo = "Activación comercial",
                descripcion = "Fin de semana de aniversario.", organizacionId = 3, responsableId = VALENTINA,
                prioridad = "Alta", estado = EstadoOportunidad.CONFIRMADA, fechaDeteccion = "15/09/2026",
                fechaEvento = "07/11/2026", horario = "11:00 a 21:00", comuna = "Viña del Mar", region = "Valparaíso",
                publicoEsperado = 8000, contactoId = 3, costoReferencial = 150000, fechaActualizacion = "05/10/2026"
            ),
            Oportunidad(
                id = EXPO, nombre = "Expo Pyme primavera", tipo = "Feria empresarial",
                descripcion = "Feria de emprendedores.", organizacionId = 4, responsableId = VALENTINA,
                prioridad = "Baja", estado = EstadoOportunidad.IDENTIFICADA, fechaDeteccion = "18/10/2026",
                fechaEvento = "28/11/2026", horario = "10:00 a 19:00", comuna = "Santiago", region = "Metropolitana",
                publicoEsperado = 1500, fechaActualizacion = "18/10/2026"
            )
        )

        fun seguimientosIniciales() = listOf(
            Seguimiento(
                id = 1, oportunidadId = FERIA, usuarioId = DIEGO, tipoAccion = "Primer contacto", fecha = "03/10/2026",
                resultado = "Pidió una presentación de la agencia.", proximaAccion = "Enviar propuesta", fechaProxima = "10/10/2026"
            ),
            Seguimiento(
                id = 2, oportunidadId = FERIA, usuarioId = DIEGO, tipoAccion = "Envío de propuesta", fecha = "10/10/2026",
                resultado = "Propuesta enviada por correo (ficticio).", proximaAccion = "Llamar para confirmar", fechaProxima = "18/10/2026"
            )
        )
    }
}
