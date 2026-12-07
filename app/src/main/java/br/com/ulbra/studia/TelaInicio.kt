package br.com.ulbra.studia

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
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun TelaInicio(
    logado: Boolean,
    preferencias: PreferenciasStudia?,
    totalDisciplinas: Int,
    atividades: List<Atividade>,
    aoLoginConcluido: () -> Unit,
    aoIrParaDisciplinas: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CabecalhoStudia()

        if (!logado) {
            LoginStudia(
                preferencias = preferencias,
                aoLoginConcluido = aoLoginConcluido
            )
        } else {
            val nome = preferencias?.nome.orEmpty()
            if (nome.isNotBlank()) {
                Text(
                    text = "Olá, $nome!",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            CartaoResumo(totalDisciplinas = totalDisciplinas)
            BlocoProximosPrazos(atividades = atividades)
            BlocoFeriados()
            CartaoIrParaDisciplinas(aoIrParaDisciplinas = aoIrParaDisciplinas)
        }
    }
}

@Composable
private fun LoginStudia(
    preferencias: PreferenciasStudia?,
    aoLoginConcluido: () -> Unit
) {
    val contexto = LocalContext.current
    val escopo = rememberCoroutineScope()
    val p = preferencias

    if (p == null) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Text(
                text = "Carregando dados de acesso...",
                modifier = Modifier.padding(24.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    var nome by rememberSaveable(p.nome) { mutableStateOf(p.nome) }
    var email by rememberSaveable(p.email) { mutableStateOf(p.email) }
    var senha by rememberSaveable { mutableStateOf("") }

    val erroNome = if (nome.isNotBlank() && nome.trim().length < 2) {
        "Use pelo menos 2 letras."
    } else {
        null
    }

    val entrarHabilitado = nome.trim().length >= 2 &&
        email.isNotBlank() && senha.isNotBlank()

    FormularioLogin(
        nome = nome,
        email = email,
        senha = senha,
        erroNome = erroNome,
        entrarHabilitado = entrarHabilitado,
        aoMudarNome = { nome = it },
        aoMudarEmail = { email = it },
        aoMudarSenha = { senha = it },
        aoEntrar = {
            escopo.launch {
                salvarNome(contexto, nome.trim())
                salvarEmail(contexto, email.trim())
                aoLoginConcluido()
            }
        }
    )
}

@Composable
private fun FormularioLogin(
    nome: String,
    email: String,
    senha: String,
    erroNome: String?,
    entrarHabilitado: Boolean,
    aoMudarNome: (String) -> Unit,
    aoMudarEmail: (String) -> Unit,
    aoMudarSenha: (String) -> Unit,
    aoEntrar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Entrar",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedTextField(
                value = nome,
                onValueChange = aoMudarNome,
                label = { Text("Nome") },
                singleLine = true,
                isError = erroNome != null,
                supportingText = {
                    if (erroNome != null) Text(erroNome)
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = email,
                onValueChange = aoMudarEmail,
                label = { Text("E-mail") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = senha,
                onValueChange = aoMudarSenha,
                label = { Text("Senha") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = aoEntrar,
                enabled = entrarHabilitado,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text("Entrar")
            }
        }
    }
}

@Composable
private fun CabecalhoStudia() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.School,
            contentDescription = "Ícone do aplicativo Studia",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(56.dp)
        )

        Text(
            text = "Studia",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = "Organize suas disciplinas e acompanhe seus prazos em um só lugar.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CartaoResumo(totalDisciplinas: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Minhas disciplinas",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
            )

            Text(
                text = resumoDisciplinas(totalDisciplinas),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun BlocoProximosPrazos(atividades: List<Atividade>) {
    val hoje = LocalDate.now()
    val proximas = atividades
        .mapNotNull { atividade ->
            dataAtividadeOuNull(atividade.dataEntrega)?.let { data -> atividade to data }
        }
        .filter { (_, data) -> data.isAfter(hoje) }
        .sortedBy { (_, data) -> data }
        .take(3)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Event,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Próximos prazos",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            if (proximas.isEmpty()) {
                Text(
                    text = "Nenhum prazo futuro cadastrado.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                proximas.forEach { (atividade, _) ->
                    Column {
                        Text(
                            text = "${atividade.dataEntrega} · ${atividade.titulo}",
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = atividade.nomeDisciplina,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CartaoIrParaDisciplinas(aoIrParaDisciplinas: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Gerenciar disciplinas",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Cadastre matérias, acompanhe atividades e veja o próximo prazo de cada disciplina.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Button(
                onClick = aoIrParaDisciplinas,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .semantics { contentDescription = "Ir para a tela de disciplinas" }
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.School, contentDescription = null)
                    Text("Ir para Disciplinas")
                }
            }
        }
    }
}
