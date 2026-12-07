package br.com.ulbra.studia

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val AzulStudia = Color(0xFF2457C5)
val AzulEscuro = Color(0xFF17345C)
val FundoStudia = Color(0xFFF4F7FE)
val VerdeSucesso = Color(0xFF1F7A4D)

private val CoresClaras = lightColorScheme(
    primary = AzulStudia,
    onPrimary = Color.White,
    primaryContainer = AzulEscuro,
    onPrimaryContainer = Color.White,
    secondary = VerdeSucesso,
    background = FundoStudia,
    surface = Color.White,
    surfaceVariant = FundoStudia,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color.White,
    onBackground = AzulEscuro,
    onSurface = AzulEscuro,
    onSurfaceVariant = AzulEscuro.copy(alpha = 0.75f)
)

private val CoresEscuras = darkColorScheme(
    primary = Color(0xFF9DB7FF),
    onPrimary = Color(0xFF002F6C),
    primaryContainer = Color(0xFF17345C),
    onPrimaryContainer = Color(0xFFE7EEFF),
    secondary = Color(0xFF7FD7A8),
    background = Color(0xFF101318),
    surface = Color(0xFF171B22),
    surfaceVariant = Color(0xFF222832),
    surfaceContainer = Color(0xFF171B22),
    surfaceContainerHigh = Color(0xFF202630),
    surfaceContainerHighest = Color(0xFF282F3A),
    onBackground = Color(0xFFE7EAF0),
    onSurface = Color(0xFFE7EAF0),
    onSurfaceVariant = Color(0xFFBEC6D3)
)

@Composable
fun TemaStudia(
    temaEscuro: Boolean = false,
    conteudo: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (temaEscuro) CoresEscuras else CoresClaras,
        content = conteudo
    )
}
