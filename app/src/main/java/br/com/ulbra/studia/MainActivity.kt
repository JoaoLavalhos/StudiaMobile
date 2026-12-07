package br.com.ulbra.studia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val preferencias by remember { lerPreferencias(this) }
                .collectAsState(initial = null)

            TemaStudia(temaEscuro = preferencias?.temaEscuro ?: false) {
                AppStudia(preferencias = preferencias)
            }
        }
    }
}
