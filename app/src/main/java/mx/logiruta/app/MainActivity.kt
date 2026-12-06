package mx.logiruta.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import mx.logiruta.app.ui.LogiRutaTema

/**
 * Actividad unica. El contenido (AppContenido) lo define cada sabor:
 * src/conductor/... o src/cliente/...
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LogiRutaTema {
                AppContenido()
            }
        }
    }
}
