package mx.logiruta.app

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import mx.logiruta.app.data.Datos
import mx.logiruta.app.data.Parada
import mx.logiruta.app.ui.Barra
import mx.logiruta.app.ui.PieVersion

/** Sabor "conductor": app de uso interno para repartidores. */
@Composable
fun AppContenido() {
    var sesion by remember { mutableStateOf<String?>(null) }
    Scaffold(topBar = { Barra("LogiRuta Conductor") }) { relleno ->
        Box(Modifier.padding(relleno).fillMaxSize()) {
            val usuario = sesion
            if (usuario == null) {
                PantallaLogin { sesion = it }
            } else {
                PantallaRuta(usuario) { sesion = null }
            }
        }
    }
}

@Composable
private fun PantallaLogin(alEntrar: (String) -> Unit) {
    var usuario by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Acceso para repartidores", style = MaterialTheme.typography.headlineSmall)
        Text("Aplicación de uso interno de LogiRuta. No disponible al público.")
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = usuario,
            onValueChange = { usuario = it },
            label = { Text("Usuario") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = clave,
            onValueChange = { clave = it },
            label = { Text("Contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        val mensaje = error
        if (mensaje != null) {
            Text(mensaje, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                if (Datos.validarConductor(usuario, clave)) {
                    alEntrar(usuario.trim())
                } else {
                    error = "Usuario o contraseña incorrectos"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Entrar") }
        Spacer(Modifier.height(16.dp))
        PieVersion()
    }
}

@Composable
private fun PantallaRuta(usuario: String, alSalir: () -> Unit) {
    val contexto = LocalContext.current
    val entregas = remember { mutableStateMapOf<Int, String>() }
    var seleccion by remember { mutableStateOf<Parada?>(null) }
    var nota by remember { mutableStateOf("") }
    var ubicacion by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(contexto, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val pedirUbicacion = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        ubicacion = it
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Hola, $usuario", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Compartir mi ubicación", Modifier.weight(1f))
            Switch(
                checked = ubicacion,
                onCheckedChange = { activar ->
                    if (activar) {
                        pedirUbicacion.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    } else {
                        ubicacion = false
                    }
                }
            )
        }
        Text(
            if (ubicacion) "Ubicación activa (solo mientras la app está en uso)"
            else "Ubicación desactivada",
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Entregas: ${entregas.size} de ${Datos.paradas.size}",
            fontWeight = FontWeight.Bold
        )
        LazyColumn(Modifier.weight(1f)) {
            items(Datos.paradas, key = { it.id }) { parada ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Text(parada.cliente, fontWeight = FontWeight.Bold)
                        Text(parada.direccion)
                        val evidencia = entregas[parada.id]
                        if (evidencia == null) {
                            Button(onClick = { seleccion = parada; nota = "" }) {
                                Text("Registrar entrega")
                            }
                        } else {
                            Text(
                                "Entregado · recibió: $evidencia",
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            }
        }
        TextButton(onClick = alSalir) { Text("Cerrar sesión") }
        PieVersion()
    }

    val parada = seleccion
    if (parada != null) {
        AlertDialog(
            onDismissRequest = { seleccion = null },
            title = { Text("Evidencia de entrega") },
            text = {
                Column {
                    Text(parada.direccion)
                    OutlinedTextField(
                        value = nota,
                        onValueChange = { nota = it },
                        label = { Text("Nombre de quien recibe") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = nota.isNotBlank(),
                    onClick = {
                        entregas[parada.id] = nota.trim()
                        seleccion = null
                    }
                ) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { seleccion = null }) { Text("Cancelar") } }
        )
    }
}
