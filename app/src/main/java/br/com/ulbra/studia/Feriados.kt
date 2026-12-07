package br.com.ulbra.studia

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.io.IOException
import java.time.LocalDate
import java.time.Year
import java.time.format.DateTimeFormatter

data class Feriado(
    val date: String,
    val name: String
)

interface ApiDeFeriados {

    @GET("api/feriados/v1/{ano}")
    suspend fun listar(@Path("ano") ano: Int): List<Feriado>
}

object Feriados {
    private val api: ApiDeFeriados = Retrofit.Builder()
        .baseUrl("https://brasilapi.com.br/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiDeFeriados::class.java)

    suspend fun buscar(ano: Int): List<Feriado> = api.listar(ano)
}

sealed interface EstadoDosFeriados {
    data object Carregando : EstadoDosFeriados
    data class Pronto(val feriados: List<Feriado>) : EstadoDosFeriados
    data class Erro(val mensagem: String) : EstadoDosFeriados
}

@Composable
fun BlocoFeriados() {
    val ano = Year.now().value
    val hoje = LocalDate.now()

    var tentativa by rememberSaveable { mutableIntStateOf(0) }
    var estado by remember { mutableStateOf<EstadoDosFeriados>(EstadoDosFeriados.Carregando) }

    LaunchedEffect(ano, tentativa) {
        estado = EstadoDosFeriados.Carregando
        estado = try {
            val proximos = Feriados.buscar(ano)
                .filter { feriado ->
                    runCatching { LocalDate.parse(feriado.date) }
                        .getOrNull()
                        ?.let { data -> !data.isBefore(hoje) }
                        ?: false
                }
                .take(3)

            EstadoDosFeriados.Pronto(proximos)
        } catch (e: IOException) {
            EstadoDosFeriados.Erro("Sem conexão com a internet.")
        } catch (e: HttpException) {
            EstadoDosFeriados.Erro("O serviço de feriados respondeu com erro ${e.code()}.")
        } catch (_: Exception) {
            EstadoDosFeriados.Erro("Não foi possível carregar os feriados. Tente novamente.")
        }
    }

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
            Text(
                text = "Próximos feriados",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            when (val e = estado) {
                EstadoDosFeriados.Carregando -> Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                    Text("Buscando feriados de $ano...")
                }

                is EstadoDosFeriados.Pronto -> {
                    if (e.feriados.isEmpty()) {
                        Text("Não há mais feriados nacionais neste ano.")
                    } else {
                        e.feriados.forEach { feriado ->
                            Text(
                                text = "${formatarDataFeriado(feriado.date)} - ${feriado.name}",
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                is EstadoDosFeriados.Erro -> Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(e.mensagem, color = MaterialTheme.colorScheme.onSurface)
                    OutlinedButton(onClick = { tentativa++ }) {
                        Text("Tentar de novo")
                    }
                }
            }
        }
    }
}

private val formatoFeriado = DateTimeFormatter.ofPattern("dd/MM")

private fun formatarDataFeriado(data: String): String =
    runCatching { LocalDate.parse(data).format(formatoFeriado) }
        .getOrDefault(data)
