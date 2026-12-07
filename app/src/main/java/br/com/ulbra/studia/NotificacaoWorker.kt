package br.com.ulbra.studia

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle
import java.util.Locale
import java.util.concurrent.TimeUnit

class NotificacaoWorker(
    contexto: Context,
    parametros: WorkerParameters
) : Worker(contexto, parametros) {

    override fun doWork(): Result {
        val titulo = inputData.getString(CHAVE_TITULO) ?: return Result.failure()
        val disciplina = inputData.getString(CHAVE_DISCIPLINA) ?: return Result.failure()
        val mensagem = inputData.getString(CHAVE_MENSAGEM) ?: return Result.failure()

        criarCanalNotificacao(applicationContext)

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return Result.success()
        }

        val abrirApp = Intent(applicationContext, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            titulo.hashCode(),
            abrirApp,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificacao = NotificationCompat.Builder(applicationContext, CANAL_PRAZOS)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(titulo)
            .setContentText("$disciplina • $mensagem")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(
            nomeTrabalho(titulo, disciplina, inputData.getString(CHAVE_DATA).orEmpty()).hashCode(),
            notificacao
        )

        return Result.success()
    }
}

private const val CANAL_PRAZOS = "prazos_atividades"
private const val CHAVE_TITULO = "titulo"
private const val CHAVE_DISCIPLINA = "disciplina"
private const val CHAVE_DATA = "data"
private const val CHAVE_MENSAGEM = "mensagem"

private val FORMATO_DATA = DateTimeFormatter
    .ofPattern("dd/MM/uuuu", Locale("pt", "BR"))
    .withResolverStyle(ResolverStyle.STRICT)

fun agendarNotificacaoAtividade(
    contexto: Context,
    atividade: Atividade
) {
    val dataEntrega = converterData(atividade.dataEntrega) ?: return
    val hoje = LocalDate.now()

    if (dataEntrega.isBefore(hoje)) return

    val agora = ZonedDateTime.now()
    val momentoDoAviso = dataEntrega
        .minusDays(1)
        .atTime(9, 0)
        .atZone(agora.zone)

    val atrasoMillis = if (momentoDoAviso.isAfter(agora)) {
        Duration.between(agora, momentoDoAviso).toMillis()
    } else {
        0L
    }

    val mensagem = if (dataEntrega == hoje) {
        "vence hoje."
    } else {
        "vence amanhã."
    }

    val dados = workDataOf(
        CHAVE_TITULO to atividade.titulo,
        CHAVE_DISCIPLINA to atividade.nomeDisciplina,
        CHAVE_DATA to atividade.dataEntrega,
        CHAVE_MENSAGEM to mensagem
    )

    val pedido = OneTimeWorkRequestBuilder<NotificacaoWorker>()
        .setInitialDelay(atrasoMillis, TimeUnit.MILLISECONDS)
        .setInputData(dados)
        .build()

    WorkManager.getInstance(contexto).enqueueUniqueWork(
        nomeTrabalho(atividade),
        ExistingWorkPolicy.REPLACE,
        pedido
    )
}

fun cancelarNotificacaoAtividade(
    contexto: Context,
    atividade: Atividade
) {
    WorkManager.getInstance(contexto).cancelUniqueWork(nomeTrabalho(atividade))
}

private fun nomeTrabalho(atividade: Atividade): String =
    nomeTrabalho(atividade.titulo, atividade.nomeDisciplina, atividade.dataEntrega)

private fun nomeTrabalho(
    titulo: String,
    disciplina: String,
    data: String
): String = "studia_${titulo}_${disciplina}_${data}"

private fun converterData(texto: String): LocalDate? =
    try {
        LocalDate.parse(texto, FORMATO_DATA)
    } catch (_: Exception) {
        null
    }

private fun criarCanalNotificacao(contexto: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val canal = NotificationChannel(
            CANAL_PRAZOS,
            "Prazos de atividades",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Avisos de atividades, trabalhos e provas próximos da data de entrega."
        }

        val gerenciador = contexto.getSystemService(NotificationManager::class.java)
        gerenciador.createNotificationChannel(canal)
    }
}
