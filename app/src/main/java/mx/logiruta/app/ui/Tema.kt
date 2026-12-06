package mx.logiruta.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Colores = lightColorScheme(
    primary = Color(0xFF0D47A1),
    onPrimary = Color.White,
    secondary = Color(0xFFF29F05),
    tertiary = Color(0xFF2E7D32)
)

@Composable
fun LogiRutaTema(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colores, content = content)
}
