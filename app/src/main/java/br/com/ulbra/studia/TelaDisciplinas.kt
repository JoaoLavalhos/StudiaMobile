package br.com.ulbra.studia

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.LocalDate

@Composable
fun TelaDisciplinas(
    disciplinas: List<DisciplinaBanco>,
    atividades: List<Atividade>,
    aoAdicionarDisciplina: (String) -> Unit,
    aoRemoverDisciplina: (DisciplinaBanco) -> Unit,
    aoAbrirDisciplina: (DisciplinaBanco) -> Unit
) {
    var nomeDisciplina by rememberSaveable { mutableStateOf("") }
    var mensagemFeedback by rememberSaveable { mutableStateOf("") }
    var disciplinaParaExcluirId by rememberSaveable { mutableStateOf<Long?>(null) }

    val nomesDisciplinas = disciplinas.map { it.nome }
    val erro = if (nomeDisciplina.isBlank()) {
        null
    } else {
        validarNomeDisciplina(nomeDisciplina, nomesDisciplinas)
    }
    val salvarHabilitado = nomeDisciplina.isNotBlank() && erro == null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        FormularioDisciplina(
            nome = nomeDisciplina,
            erro = erro,
            salvarHabilitado = salvarHabilitado,
            aoMudarNome = { nomeDisciplina = it },
            aoSalvar = {
                val erroAtual = validarNomeDisciplina(nomeDisciplina, nomesDisciplinas)
                if (erroAtual == null) {
                    val nomeFinal = nomeDisciplina.trim()
                    aoAdicionarDisciplina(nomeFinal)
                    nomeDisciplina = ""
                    mensagemFeedback = "Disciplina cadastrada: $nomeFinal"
                }
            },
            aoCancelar = { nomeDisciplina = "" }
        )

        if (mensagemFeedback.isNotBlank()) {
            FeedbackSucesso(texto = mensagemFeedback)
        }

        ListaDisciplinas(
            disciplinas = disciplinas,
            atividades = atividades,
            aoAbrir = aoAbrirDisciplina,
            aoRemover = { disciplina -> disciplinaParaExcluirId = disciplina.id }
        )
    }

    val disciplinaParaExcluir = disciplinaParaExcluirId?.let { id ->
        disciplinas.firstOrNull { it.id == id }
    }

    if (disciplinaParaExcluir != null) {
        AlertDialog(
            onDismissRequest = { disciplinaParaExcluirId = null },
            title = { Text("Excluir disciplina?") },
            text = {
                Text(
                    "A disciplina \"${disciplinaParaExcluir.nome}\" e todas as atividades dela serão removidas."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        aoRemoverDisciplina(disciplinaParaExcluir)
                        mensagemFeedback = "Disciplina removida: ${disciplinaParaExcluir.nome}"
                        disciplinaParaExcluirId = null
                    }
                ) {
                    Text("Excluir")
                }
            },
            dismissButton = {
                TextButton(onClick = { disciplinaParaExcluirId = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun FeedbackSucesso(texto: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Mensagem de sucesso",
                tint = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = texto,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun FormularioDisciplina(
    nome: String,
    erro: String?,
    salvarHabilitado: Boolean,
    aoMudarNome: (String) -> Unit,
    aoSalvar: () -> Unit,
    aoCancelar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Cadastrar disciplina",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedTextField(
                value = nome,
                onValueChange = aoMudarNome,
                label = { Text("Nome da disciplina") },
                placeholder = { Text("Ex: Programação Mobile") },
                singleLine = true,
                isError = erro != null,
                supportingText = {
                    if (erro != null) Text(erro) else Text("Use pelo menos 3 letras.")
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    keyboardType = KeyboardType.Text
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = aoCancelar,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text("Cancelar")
                }

                Button(
                    onClick = aoSalvar,
                    enabled = salvarHabilitado,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text("Salvar")
                }
            }
        }
    }
}

@Composable
private fun ListaDisciplinas(
    disciplinas: List<DisciplinaBanco>,
    atividades: List<Atividade>,
    aoAbrir: (DisciplinaBanco) -> Unit,
    aoRemover: (DisciplinaBanco) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Disciplinas cadastradas",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        if (disciplinas.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Text(
                    text = "Nenhuma disciplina cadastrada. Adicione sua primeira disciplina acima.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                )
            }
        }

        disciplinas.forEach { disciplina ->
            val atividadesDaDisciplina = atividades.filter { atividade ->
                atividade.disciplinaId == disciplina.id
            }
            val proxima = atividadesDaDisciplina
                .mapNotNull { atividade ->
                    dataAtividadeOuNull(atividade.dataEntrega)?.let { data -> atividade to data }
                }
                .filter { (_, data) -> data.isAfter(LocalDate.now()) }
                .minByOrNull { (_, data) -> data }
                ?.first

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, top = 12.dp, end = 8.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { aoAbrir(disciplina) }
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = disciplina.nome,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (atividadesDaDisciplina.size == 1) {
                                "1 atividade"
                            } else {
                                "${atividadesDaDisciplina.size} atividades"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (proxima == null) {
                                "Nenhum prazo futuro"
                            } else {
                                "Próxima: ${proxima.titulo} · ${proxima.dataEntrega}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = { aoRemover(disciplina) },
                        modifier = Modifier
                            .size(48.dp)
                            .semantics {
                                contentDescription = "Remover disciplina ${disciplina.nome}"
                            }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
