package mx.logiruta.app

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import mx.logiruta.app.data.Datos
import mx.logiruta.app.data.Paquete
import mx.logiruta.app.ui.Barra
import mx.logiruta.app.ui.PieVersion

/** Sabor "cliente": app publica para rastrear paquetes. */
@Composable
fun AppContenido() {
    val mensajes = remember { SnackbarHostState() }
    val alcance = rememberCoroutineScope()
    Scaffold(
        topBar = { Barra("LogiRuta") },
        snackbarHost = { SnackbarHost(mensajes) }
    ) { relleno ->
        PantallaCliente(Modifier.padding(relleno)) { texto ->
            alcance.launch { mensajes.showSnackbar(texto) }
        }
    }
}

@Composable
private fun PantallaCliente(modificador: Modifier, avisar: (String) -> Unit) {
    var guia by remember { mutableStateOf("") }
    var paquete by remember { mutableStateOf<Paquete?>(null) }
    var noEncontrado by remember { mutableStateOf(false) }
    var fecha by remember { mutableStateOf<String?>(null) }
    var notificaciones by remember { mutableStateOf(false) }
    var ubicacion by remember { mutableStateOf(false) }
    var verPrivacidad by remember { mutableStateOf(false) }

    val pedirNotificaciones = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        notificaciones = ok
        avisar(if (ok) "Notificaciones activadas" else "Permiso de notificaciones denegado")
    }
    val pedirUbicacion = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        ubicacion = ok
        avisar(if (ok) "Ubicación aproximada activada" else "Permiso de ubicación denegado")
    }

    Column(
        modificador.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 1. Rastreo
        Text("Rastrea tu paquete", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = guia,
            onValueChange = { guia = it },
            label = { Text("Número de guía (ej. LR-1001)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                paquete = Datos.buscarGuia(guia)
                noEncontrado = paquete == null
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Buscar") }
        if (noEncontrado) {
            Text("No encontramos esa guía.", color = MaterialTheme.colorScheme.error)
        }
        val encontrado = paquete
        if (encontrado != null) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("Guía ${encontrado.guia}", fontWeight = FontWeight.Bold)
                    Text("Destino: ${encontrado.destino}")
                    Spacer(Modifier.height(4.dp))
                    Datos.pasos.forEachIndexed { indice, paso ->
                        val hecho = indice <= encontrado.pasoActual
                        Text(
                            (if (hecho) "✔ " else "○ ") + paso,
                            color = if (hecho) MaterialTheme.colorScheme.tertiary
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // 2. Programar entrega
        Spacer(Modifier.height(8.dp))
        Text("Programa tu entrega", style = MaterialTheme.typography.titleMedium)
        Datos.fechasEntrega.forEach { opcion ->
            FilterChip(
                selected = fecha == opcion,
                onClick = { fecha = opcion },
                label = { Text(opcion) }
            )
        }
        Button(
            enabled = fecha != null && paquete != null,
            onClick = { avisar("Entrega programada: $fecha") },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Programar entrega") }
        if (paquete == null) {
            Text("Primero busca una guía.", style = MaterialTheme.typography.bodySmall)
        }

        // 3. Permisos con explicacion
        Spacer(Modifier.height(8.dp))
        Text("Permisos", style = MaterialTheme.typography.titleMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Avisarme del estado de mi paquete", Modifier.weight(1f))
            Switch(
                checked = notificaciones,
                onCheckedChange = { activar ->
                    if (!activar) {
                        notificaciones = false
                    } else if (Build.VERSION.SDK_INT >= 33) {
                        pedirNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        notificaciones = true
                    }
                }
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Usar mi ubicación aproximada para sugerir punto de entrega", Modifier.weight(1f))
            Switch(
                checked = ubicacion,
                onCheckedChange = { activar ->
                    if (activar) {
                        pedirUbicacion.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    } else {
                        ubicacion = false
                    }
                }
            )
        }
        Text(
            "La ubicación se usa solo mientras la app está abierta. Nunca en segundo plano.",
            style = MaterialTheme.typography.bodySmall
        )
        TextButton(onClick = { verPrivacidad = true }) { Text("Aviso de privacidad") }
        PieVersion()
    }

    if (verPrivacidad) {
        AlertDialog(
            onDismissRequest = { verPrivacidad = false },
            title = { Text("Aviso de privacidad") },
            text = {
                Text(
                    "LogiRuta usa tu número de guía para mostrarte el estado del paquete. " +
                        "Si lo permites, usa tu ubicación aproximada solo mientras la app está en uso " +
                        "y envía notificaciones sobre tu paquete. No vendemos tus datos. " +
                        "Puedes cambiar los permisos en cualquier momento desde Ajustes."
                )
            },
            confirmButton = { TextButton(onClick = { verPrivacidad = false }) { Text("Entendido") } }
        )
    }
}
