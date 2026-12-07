package br.com.ulbra.studia

fun validarNomeDisciplina(nome: String, disciplinas: List<String>): String? {
    val nomeLimpo = nome.trim()

    return when {
        nomeLimpo.isEmpty() -> "Digite o nome da disciplina."
        nomeLimpo.length < 3 -> "Use pelo menos 3 letras."
        disciplinas.any { it.equals(nomeLimpo, ignoreCase = true) } -> "Essa disciplina já foi cadastrada."
        else -> null
    }
}

fun resumoDisciplinas(total: Int): String {
    return when (total) {
        0 -> "Nenhuma disciplina ainda"
        1 -> "1 disciplina cadastrada"
        else -> "$total disciplinas cadastradas"
    }
}
