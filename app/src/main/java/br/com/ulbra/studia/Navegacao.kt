package br.com.ulbra.studia

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.launch

object RotasStudia {
    const val INICIO = "inicio"
    const val DISCIPLINAS = "disciplinas"
    const val DETALHE_DISCIPLINA = "detalheDisciplina/{disciplinaId}"
    const val NOTIFICACOES = "notificacoes"

    fun detalheDisciplina(disciplinaId: Long) = "detalheDisciplina/$disciplinaId"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppStudia(preferencias: PreferenciasStudia?) {
    val navController = rememberNavController()
    val contexto = LocalContext.current
    val escopo = rememberCoroutineScope()

    var logado by rememberSaveable { mutableStateOf(false) }
    var mostrarPerfil by rememberSaveable { mutableStateOf(false) }

    val entradaAtual by navController.currentBackStackEntryAsState()
    val rotaAtual = entradaAtual?.destination?.route.orEmpty()

    val dao = remember { BancoDoStudia.obter(contexto).dados() }

    val disciplinasBanco by remember { dao.listarDisciplinas() }
        .collectAsState(initial = emptyList())

    val atividadesBanco by remember { dao.listarAtividades() }
        .collectAsState(initial = emptyList())

    val atividades = atividadesBanco.mapNotNull { atividadeBanco ->
        val disciplina = disciplinasBanco.firstOrNull { disciplina ->
            disciplina.id == atividadeBanco.disciplinaId
        }
        disciplina?.let { atividadeBanco.paraAtividade(it.nome) }
    }

    fun irParaInicio() {
        navController.navigate(RotasStudia.INICIO) {
            popUpTo(RotasStudia.INICIO) { inclusive = false }
            launchSingleTop = true
        }
    }

    fun irParaDisciplinas() {
        navController.navigate(RotasStudia.DISCIPLINAS) {
            popUpTo(RotasStudia.INICIO) { inclusive = false }
            launchSingleTop = true
        }
    }

    fun irParaNotificacoes() {
        navController.navigate(RotasStudia.NOTIFICACOES) {
            popUpTo(RotasStudia.INICIO) { inclusive = false }
            launchSingleTop = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Studia") },
                actions = {
                    if (logado && rotaAtual == RotasStudia.INICIO) {
                        IconButton(onClick = { mostrarPerfil = true }) {
                            Icon(
                                imageVector = Icons.Filled.AccountCircle,
                                contentDescription = "Abrir perfil e configurações"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            if (logado) {
                NavigationBar {
                    NavigationBarItem(
                        selected = rotaAtual == RotasStudia.INICIO,
                        onClick = { irParaInicio() },
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        label = { Text("Início") }
                    )

                    NavigationBarItem(
                        selected = rotaAtual.startsWith("disciplinas") ||
                            rotaAtual.startsWith("detalheDisciplina"),
                        onClick = { irParaDisciplinas() },
                        icon = { Icon(Icons.Default.School, contentDescription = null) },
                        label = { Text("Disciplinas") }
                    )

                    NavigationBarItem(
                        selected = rotaAtual == RotasStudia.NOTIFICACOES,
                        onClick = { irParaNotificacoes() },
                        icon = { Icon(Icons.Default.Notifications, contentDescription = null) },
                        label = { Text("Notificações") }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = RotasStudia.INICIO,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(RotasStudia.INICIO) {
                TelaInicio(
                    logado = logado,
                    preferencias = preferencias,
                    totalDisciplinas = disciplinasBanco.size,
                    atividades = atividades,
                    aoLoginConcluido = { logado = true },
                    aoIrParaDisciplinas = { irParaDisciplinas() }
                )
            }

            composable(RotasStudia.DISCIPLINAS) {
                TelaDisciplinas(
                    disciplinas = disciplinasBanco,
                    atividades = atividades,
                    aoAdicionarDisciplina = { nome ->
                        escopo.launch {
                            dao.inserirDisciplina(DisciplinaBanco(nome = nome))
                        }
                    },
                    aoRemoverDisciplina = { disciplina ->
                        val atividadesDaDisciplina = atividades.filter { atividade ->
                            atividade.disciplinaId == disciplina.id
                        }

                        atividadesDaDisciplina.forEach { atividade ->
                            cancelarNotificacaoAtividade(contexto, atividade)
                        }

                        escopo.launch {
                            atividadesDaDisciplina.forEach { atividade ->
                                apagarFotoAtividade(atividade.caminhoFoto)
                            }

                            dao.apagarDisciplina(disciplina.id)
                        }
                    },
                    aoAbrirDisciplina = { disciplina ->
                        navController.navigate(RotasStudia.detalheDisciplina(disciplina.id))
                    }
                )
            }

            composable(RotasStudia.NOTIFICACOES) {
                TelaNotificacoes(atividades = atividades)
            }

            composable(
                route = RotasStudia.DETALHE_DISCIPLINA,
                arguments = listOf(
                    navArgument("disciplinaId") { type = NavType.LongType }
                )
            ) { entrada ->
                val disciplinaId = entrada.arguments?.getLong("disciplinaId") ?: 0L
                val disciplina = disciplinasBanco.firstOrNull { it.id == disciplinaId }

                if (disciplina == null) {
                    Text("Disciplina não encontrada.")
                } else {
                    TelaDetalheDisciplina(
                        disciplinaId = disciplina.id,
                        nomeDisciplina = disciplina.nome,
                        atividades = atividades.filter { atividade ->
                            atividade.disciplinaId == disciplina.id
                        },
                        aoVoltar = { navController.popBackStack() },
                        aoAdicionarAtividade = { atividade ->
                            escopo.launch {
                                val caminhoFoto = atividade.foto?.let { foto ->
                                    salvarFotoAtividade(contexto, foto)
                                }
                                val atividadeComFoto = atividade.copy(caminhoFoto = caminhoFoto)

                                dao.inserirAtividade(atividadeComFoto.paraBanco())
                                agendarNotificacaoAtividade(contexto, atividadeComFoto)
                            }
                        },
                        aoAtualizarAtividade = { atividadeAntiga, atividadeNova ->
                            cancelarNotificacaoAtividade(contexto, atividadeAntiga)

                            escopo.launch {
                                val caminhoFoto = atividadeNova.foto?.let { foto ->
                                    salvarFotoAtividade(contexto, foto)
                                }

                                val atividadeAtualizada = atividadeNova.copy(
                                    id = atividadeAntiga.id,
                                    caminhoFoto = caminhoFoto
                                )

                                dao.atualizarAtividade(atividadeAtualizada.paraBanco())
                                apagarFotoAtividade(atividadeAntiga.caminhoFoto)
                                agendarNotificacaoAtividade(contexto, atividadeAtualizada)
                            }
                        },
                        aoRemoverAtividade = { atividade ->
                            cancelarNotificacaoAtividade(contexto, atividade)
                            escopo.launch {
                                dao.apagarAtividade(atividade.id)
                                apagarFotoAtividade(atividade.caminhoFoto)
                            }
                        }
                    )
                }
            }
        }
    }

    val p = preferencias
    if (mostrarPerfil && p != null) {
        PerfilStudia(
            preferencias = p,
            aoFechar = { mostrarPerfil = false },
            aoSalvarNome = { nome ->
                escopo.launch { salvarNome(contexto, nome) }
            },
            aoMudarTema = { temaEscuro ->
                escopo.launch { salvarTemaEscuro(contexto, temaEscuro) }
            },
            aoSair = {
                mostrarPerfil = false
                logado = false
                irParaInicio()
            }
        )
    }
}
