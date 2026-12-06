package mx.logiruta.app.data

data class Parada(val id: Int, val cliente: String, val direccion: String)

data class Paquete(
    val guia: String,
    val destino: String,
    val pasoActual: Int
)

/** Datos de demostracion (sin servidor). */
object Datos {

    // Credenciales de demostracion del repartidor
    private const val USUARIO = "conductor"
    private const val CLAVE = "LogiRuta2026"

    fun validarConductor(usuario: String, clave: String): Boolean =
        usuario.trim() == USUARIO && clave == CLAVE

    val paradas = listOf(
        Parada(1, "Tienda Aurora", "Av. Morelos 120, Cuernavaca"),
        Parada(2, "Papelería Central", "Calle Hidalgo 45, Jiutepec"),
        Parada(3, "Electrónica Zapata", "Blvd. Cuauhnáhuac 300, Cuernavaca"),
        Parada(4, "Casa Marisol", "Calle Reforma 18, Temixco")
    )

    val pasos = listOf("Pedido registrado", "Recolectado", "En ruta", "Entregado")

    private val paquetes = listOf(
        Paquete("LR-1001", "Cuernavaca, Morelos", 2),
        Paquete("LR-1002", "Jiutepec, Morelos", 3),
        Paquete("LR-1003", "Temixco, Morelos", 0)
    )

    fun buscarGuia(guia: String): Paquete? =
        paquetes.firstOrNull { it.guia.equals(guia.trim(), ignoreCase = true) }

    val fechasEntrega = listOf("Mañana 9:00-12:00", "Mañana 12:00-15:00", "Pasado mañana 9:00-12:00")
}
