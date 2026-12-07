package br.com.ulbra.studia

import android.graphics.Bitmap
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle
import java.util.Locale

data class Atividade(
    val disciplinaId: Long = 0,
    val nomeDisciplina: String,
    val titulo: String,
    val tipo: String,
    val descricao: String,
    val dataEntrega: String,
    val foto: Bitmap? = null,
    val caminhoFoto: String? = null,
    val id: Long = 0
)

private val FORMATO_DATA_ATIVIDADE = DateTimeFormatter
    .ofPattern("dd/MM/uuuu", Locale("pt", "BR"))
    .withResolverStyle(ResolverStyle.STRICT)

fun validarDataAtividade(data: String): String? {
    val dataLimpa = data.trim()

    if (dataLimpa.isEmpty()) {
        return "Digite a data de entrega."
    }

    val dataConvertida = try {
        LocalDate.parse(dataLimpa, FORMATO_DATA_ATIVIDADE)
    } catch (_: Exception) {
        return "Digite uma data válida no formato dd/MM/aaaa."
    }

    if (!dataConvertida.isAfter(LocalDate.now())) {
        return "A data de entrega deve ser posterior à data atual."
    }

    return null
}

fun validarTituloAtividade(
    titulo: String,
    atividadesDaDisciplina: List<Atividade>,
    idEmEdicao: Long? = null
): String? {
    val tituloLimpo = titulo.trim()

    if (tituloLimpo.isEmpty()) {
        return "Digite o título da atividade."
    }

    val repetido = atividadesDaDisciplina.any { atividade ->
        atividade.id != idEmEdicao &&
            atividade.titulo.equals(tituloLimpo, ignoreCase = true)
    }

    return if (repetido) {
        "Já existe uma atividade com esse título nesta disciplina."
    } else {
        null
    }
}

fun dataAtividadeOuNull(data: String): LocalDate? =
    try {
        LocalDate.parse(data.trim(), FORMATO_DATA_ATIVIDADE)
    } catch (_: Exception) {
        null
    }
