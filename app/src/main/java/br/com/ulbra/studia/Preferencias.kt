package br.com.ulbra.studia

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "preferencias"
)

private val CHAVE_EMAIL = stringPreferencesKey("email_usuario")
private val CHAVE_NOME = stringPreferencesKey("nome_usuario")
private val CHAVE_TEMA_ESCURO = booleanPreferencesKey("tema_escuro")

data class PreferenciasStudia(
    val email: String = "",
    val nome: String = "",
    val temaEscuro: Boolean = false
)

fun lerPreferencias(contexto: Context): Flow<PreferenciasStudia> =
    contexto.dataStore.data.map { preferencias ->
        PreferenciasStudia(
            email = preferencias[CHAVE_EMAIL] ?: "",
            nome = preferencias[CHAVE_NOME] ?: "",
            temaEscuro = preferencias[CHAVE_TEMA_ESCURO] ?: false
        )
    }

suspend fun salvarEmail(contexto: Context, email: String) {
    contexto.dataStore.edit { preferencias ->
        preferencias[CHAVE_EMAIL] = email
    }
}

suspend fun salvarNome(contexto: Context, nome: String) {
    contexto.dataStore.edit { preferencias ->
        preferencias[CHAVE_NOME] = nome
    }
}

suspend fun salvarTemaEscuro(contexto: Context, temaEscuro: Boolean) {
    contexto.dataStore.edit { preferencias ->
        preferencias[CHAVE_TEMA_ESCURO] = temaEscuro
    }
}
