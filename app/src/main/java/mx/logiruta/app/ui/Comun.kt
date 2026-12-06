package mx.logiruta.app.ui

import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import mx.logiruta.app.BuildConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Barra(titulo: String) {
    CenterAlignedTopAppBar(
        title = { Text(titulo) },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = Color.White
        )
    )
}

/** Muestra la version y el identificador del paquete (util para comprobar que instalaste el APK correcto). */
@Composable
fun PieVersion() {
    Text(
        text = "Versión ${BuildConfig.VERSION_NAME} · ${BuildConfig.APPLICATION_ID}",
        style = MaterialTheme.typography.bodySmall
    )
}
