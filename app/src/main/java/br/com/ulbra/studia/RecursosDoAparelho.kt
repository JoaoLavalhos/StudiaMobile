package br.com.ulbra.studia

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun BlocoRecursosDoAparelho(
    foto: Bitmap?,
    aoFotografar: (Bitmap) -> Unit
) {
    var avisoFoto by rememberSaveable { mutableStateOf<String?>(null) }

    val tirarFoto = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { imagem ->
        if (imagem != null) {
            aoFotografar(imagem)
            avisoFoto = null
        } else {
            avisoFoto = "Foto cancelada. A atividade pode ser salva sem imagem."
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Foto do material (opcional)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Fotografe um enunciado ou material para consultar junto da atividade.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(onClick = { tirarFoto.launch(null) }) {
                    Icon(
                        Icons.Filled.PhotoCamera,
                        contentDescription = null
                    )

                    Text(
                        if (foto == null) "  Fotografar material"
                        else "  Tirar outra"
                    )
                }

                if (foto != null) {
                    Image(
                        bitmap = foto.asImageBitmap(),
                        contentDescription = "Foto do material de estudo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                }
            }

            if (avisoFoto != null) {
                Text(
                    text = avisoFoto.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

suspend fun salvarFotoAtividade(contexto: Context, foto: Bitmap): String =
    withContext(Dispatchers.IO) {
        val pasta = File(contexto.filesDir, "fotos_atividades").apply { mkdirs() }
        val arquivo = File(pasta, "foto_${System.currentTimeMillis()}.png")

        FileOutputStream(arquivo).use { saida ->
            foto.compress(Bitmap.CompressFormat.PNG, 100, saida)
        }

        arquivo.absolutePath
    }

fun carregarFotoAtividade(caminho: String?): Bitmap? =
    caminho?.let { BitmapFactory.decodeFile(it) }

suspend fun apagarFotoAtividade(caminho: String?) {
    if (caminho == null) return

    withContext(Dispatchers.IO) {
        File(caminho).delete()
    }
}
