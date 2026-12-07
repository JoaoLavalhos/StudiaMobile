package br.com.ulbra.studia

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun PerfilStudia(
    preferencias: PreferenciasStudia,
    aoFechar: () -> Unit,
    aoSalvarNome: (String) -> Unit,
    aoMudarTema: (Boolean) -> Unit,
    aoSair: () -> Unit
) {
    val contexto = LocalContext.current
    val versao = remember {
        contexto.packageManager.getPackageInfo(contexto.packageName, 0).versionName ?: "-"
    }

    var nome by rememberSaveable(preferencias.nome) {
        mutableStateOf(preferencias.nome)
    }

    val nomeValido = nome.trim().length >= 2

    AlertDialog(
        onDismissRequest = aoFechar,
        icon = {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = null
            )
        },
        title = { Text("Perfil e configurações") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = nome,
                    onValueChange = { nome = it },
                    label = { Text("Nome") },
                    singleLine = true,
                    isError = nome.isNotBlank() && !nomeValido,
                    supportingText = {
                        if (nome.isNotBlank() && !nomeValido) {
                            Text("Use pelo menos 2 letras.")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = preferencias.email,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tema escuro",
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Aplicar o tema em todas as telas.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = preferencias.temaEscuro,
                        onCheckedChange = aoMudarTema
                    )
                }

                HorizontalDivider()

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Info, contentDescription = null)
                    Column {
                        Text("Sobre o Studia", fontWeight = FontWeight.SemiBold)
                        Text(
                            "Organização de disciplinas, atividades e prazos · versão $versao",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                OutlinedButton(
                    onClick = aoSair,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Text(
                        text = "Sair da sessão",
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    aoSalvarNome(nome.trim())
                    aoFechar()
                },
                enabled = nomeValido
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = aoFechar) {
                Text("Fechar")
            }
        }
    )
}
