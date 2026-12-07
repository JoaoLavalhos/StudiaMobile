package br.com.ulbra.studia

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun TelaDetalheDisciplina(
    disciplinaId: Long,
    nomeDisciplina: String,
    atividades: List<Atividade>,
    aoVoltar: () -> Unit,
    aoAdicionarAtividade: (Atividade) -> Unit,
    aoAtualizarAtividade: (Atividade, Atividade) -> Unit,
    aoRemoverAtividade: (Atividade) -> Unit
) {
    var mostrarFormulario by rememberSaveable { mutableStateOf(false) }

    var titulo by rememberSaveable { mutableStateOf("") }
    var tipo by rememberSaveable { mutableStateOf("Atividade") }
    var descricao by rememberSaveable { mutableStateOf("") }
    var dataEntrega by rememberSaveable { mutableStateOf("") }

    var foto by rememberSaveable { mutableStateOf<Bitmap?>(null) }

    var atividadeEmEdicaoId by rememberSaveable { mutableStateOf<Long?>(null) }
    var atividadeParaExcluirId by rememberSaveable { mutableStateOf<Long?>(null) }
    var mensagemFeedback by rememberSaveable { mutableStateOf("") }

    val atividadeEmEdicao = atividadeEmEdicaoId?.let { id ->
        atividades.firstOrNull { atividade -> atividade.id == id }
    }

    val erroTitulo = if (titulo.isBlank()) {
        null
    } else {
        validarTituloAtividade(
            titulo = titulo,
            atividadesDaDisciplina = atividades,
            idEmEdicao = atividadeEmEdicaoId
        )
    }

    val erroData = if (dataEntrega.isBlank()) {
        null
    } else {
        validarDataAtividade(dataEntrega)
    }

    val edicaoCarregada = atividadeEmEdicaoId == null || atividadeEmEdicao != null
    val salvarHabilitado = titulo.isNotBlank() &&
        erroTitulo == null &&
        dataEntrega.isNotBlank() &&
        erroData == null &&
        edicaoCarregada

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        CabecalhoDisciplina(
            nomeDisciplina = nomeDisciplina,
            aoVoltar = aoVoltar
        )

        if (mensagemFeedback.isNotBlank() && !mostrarFormulario) {
            FeedbackAtividade(texto = mensagemFeedback)
        }

        if (mostrarFormulario) {
            FormularioAtividade(
                emEdicao = atividadeEmEdicaoId != null,
                titulo = titulo,
                tipo = tipo,
                descricao = descricao,
                dataEntrega = dataEntrega,
                foto = foto,
                erroTitulo = erroTitulo,
                erroData = erroData,
                salvarHabilitado = salvarHabilitado,
                aoMudarTitulo = { titulo = it },
                aoMudarTipo = { tipo = it },
                aoMudarDescricao = { descricao = it },
                aoMudarDataEntrega = { dataEntrega = it },
                aoFotografar = { foto = it },
                aoSalvar = {
                    val novaAtividade = Atividade(
                        disciplinaId = disciplinaId,
                        nomeDisciplina = nomeDisciplina,
                        titulo = titulo.trim(),
                        tipo = tipo,
                        descricao = descricao.trim(),
                        dataEntrega = dataEntrega.trim(),
                        foto = foto
                    )

                    val antiga = atividadeEmEdicao
                    if (antiga != null) {
                        aoAtualizarAtividade(antiga, novaAtividade)
                        mensagemFeedback = "Atividade atualizada: ${novaAtividade.titulo}"
                    } else {
                        aoAdicionarAtividade(novaAtividade)
                        mensagemFeedback = "Atividade cadastrada: ${novaAtividade.titulo}"
                    }

                    titulo = ""
                    tipo = "Atividade"
                    descricao = ""
                    dataEntrega = ""
                    foto = null
                    atividadeEmEdicaoId = null
                    mostrarFormulario = false
                },
                aoCancelar = {
                    titulo = ""
                    tipo = "Atividade"
                    descricao = ""
                    dataEntrega = ""
                    foto = null
                    atividadeEmEdicaoId = null
                    mostrarFormulario = false
                }
            )
        } else {
            ListaAtividades(
                atividades = atividades,
                aoEditarAtividade = { atividade ->
                    mensagemFeedback = ""
                    atividadeEmEdicaoId = atividade.id
                    titulo = atividade.titulo
                    tipo = atividade.tipo
                    descricao = atividade.descricao
                    dataEntrega = atividade.dataEntrega
                    foto = atividade.foto
                    mostrarFormulario = true
                },
                aoRemoverAtividade = { atividade ->
                    atividadeParaExcluirId = atividade.id
                }
            )

            Button(
                onClick = {
                    mensagemFeedback = ""
                    atividadeEmEdicaoId = null
                    titulo = ""
                    tipo = "Atividade"
                    descricao = ""
                    dataEntrega = ""
                    foto = null
                    mostrarFormulario = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text("+ Adicionar atividade")
            }
        }
    }

    val atividadeParaExcluir = atividadeParaExcluirId?.let { id ->
        atividades.firstOrNull { atividade -> atividade.id == id }
    }

    if (atividadeParaExcluir != null) {
        AlertDialog(
            onDismissRequest = { atividadeParaExcluirId = null },
            title = { Text("Excluir atividade?") },
            text = { Text("Deseja excluir \"${atividadeParaExcluir.titulo}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        aoRemoverAtividade(atividadeParaExcluir)
                        mensagemFeedback = "Atividade removida: ${atividadeParaExcluir.titulo}"
                        atividadeParaExcluirId = null
                    }
                ) {
                    Text("Excluir")
                }
            },
            dismissButton = {
                TextButton(onClick = { atividadeParaExcluirId = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun FeedbackAtividade(texto: String) {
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
private fun CabecalhoDisciplina(
    nomeDisciplina: String,
    aoVoltar: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        IconButton(onClick = aoVoltar) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Voltar para disciplinas"
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = nomeDisciplina,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Atividades da disciplina",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ListaAtividades(
    atividades: List<Atividade>,
    aoEditarAtividade: (Atividade) -> Unit,
    aoRemoverAtividade: (Atividade) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Atividades",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        if (atividades.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Text(
                    text = "Nenhuma atividade ainda. Toque em \"+ Adicionar atividade\" para começar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                )
            }
        } else {
            atividades.forEach { atividade ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = atividade.titulo,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${atividade.tipo} • ${atividade.dataEntrega}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row {
                                IconButton(onClick = { aoEditarAtividade(atividade) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = "Editar atividade"
                                    )
                                }
                                IconButton(onClick = { aoRemoverAtividade(atividade) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = "Excluir ${atividade.tipo.lowercase()}",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }

                        Text(
                            text = if (atividade.descricao.isBlank()) {
                                "Sem descrição."
                            } else {
                                atividade.descricao
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (atividade.foto != null) {
                            Image(
                                bitmap = atividade.foto.asImageBitmap(),
                                contentDescription = "Foto da atividade ${atividade.titulo}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormularioAtividade(
    emEdicao: Boolean,
    titulo: String,
    tipo: String,
    descricao: String,
    dataEntrega: String,
    foto: Bitmap?,
    erroTitulo: String?,
    erroData: String?,
    salvarHabilitado: Boolean,
    aoMudarTitulo: (String) -> Unit,
    aoMudarTipo: (String) -> Unit,
    aoMudarDescricao: (String) -> Unit,
    aoMudarDataEntrega: (String) -> Unit,
    aoFotografar: (Bitmap) -> Unit,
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
                text = if (emEdicao) "Editar atividade" else "Nova atividade",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedTextField(
                value = titulo,
                onValueChange = aoMudarTitulo,
                label = { Text("Título") },
                placeholder = { Text("Ex: Trabalho do Encontro 10") },
                singleLine = true,
                isError = erroTitulo != null,
                supportingText = {
                    if (erroTitulo != null) {
                        Text(erroTitulo)
                    } else {
                        Text("Campo obrigatório. O título deve ser único nesta disciplina.")
                    }
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    keyboardType = KeyboardType.Text
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Tipo",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Atividade", "Trabalho", "Prova").forEach { opcao ->
                    FilterChip(
                        selected = tipo == opcao,
                        onClick = { aoMudarTipo(opcao) },
                        label = { Text(opcao) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            OutlinedTextField(
                value = descricao,
                onValueChange = aoMudarDescricao,
                label = { Text("Descrição (opcional)") },
                placeholder = { Text("Detalhes, conteúdo ou instruções") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = dataEntrega,
                onValueChange = aoMudarDataEntrega,
                label = { Text("Data de entrega") },
                placeholder = { Text("Ex: 26/10/2026") },
                singleLine = true,
                isError = erroData != null,
                supportingText = {
                    if (erroData != null) {
                        Text(erroData)
                    } else {
                        Text("Use o formato dd/MM/aaaa.")
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                modifier = Modifier.fillMaxWidth()
            )

            BlocoRecursosDoAparelho(
                foto = foto,
                aoFotografar = aoFotografar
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
                    Text(if (emEdicao) "Salvar alterações" else "Salvar")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviaTelaDetalheDisciplina() {
    TemaStudia {
        TelaDetalheDisciplina(
            disciplinaId = 1,
            nomeDisciplina = "Programação Mobile",
            atividades = listOf(
                Atividade(
                    disciplinaId = 1,
                    nomeDisciplina = "Programação Mobile",
                    titulo = "Trabalho - Encontro 10",
                    tipo = "Trabalho",
                    descricao = "Implementar câmera no aplicativo.",
                    dataEntrega = "26/10/2026"
                )
            ),
            aoVoltar = {},
            aoAdicionarAtividade = {},
            aoAtualizarAtividade = { _, _ -> },
            aoRemoverAtividade = {}
        )
    }
}
