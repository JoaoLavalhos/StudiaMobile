package br.com.ulbra.studia

import android.content.Context
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "disciplinas",
    indices = [Index(value = ["nome"], unique = true)]
)
data class DisciplinaBanco(
    @ColumnInfo(collate = ColumnInfo.NOCASE) val nome: String,
    @PrimaryKey(autoGenerate = true) val id: Long = 0
)

@Entity(
    tableName = "atividades",
    foreignKeys = [
        ForeignKey(
            entity = DisciplinaBanco::class,
            parentColumns = ["id"],
            childColumns = ["disciplinaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["disciplinaId"]),
        Index(value = ["disciplinaId", "titulo"], unique = true)
    ]
)
data class AtividadeBanco(
    val disciplinaId: Long,
    @ColumnInfo(collate = ColumnInfo.NOCASE) val titulo: String,
    val tipo: String,
    val descricao: String,
    val dataEntrega: String,
    val caminhoFoto: String? = null,
    @PrimaryKey(autoGenerate = true) val id: Long = 0
)

@Dao
interface StudiaDao {

    @Query("SELECT * FROM disciplinas ORDER BY id ASC")
    fun listarDisciplinas(): Flow<List<DisciplinaBanco>>

    @Query("SELECT * FROM atividades ORDER BY id ASC")
    fun listarAtividades(): Flow<List<AtividadeBanco>>

    @Insert
    suspend fun inserirDisciplina(disciplina: DisciplinaBanco): Long

    @Query("DELETE FROM disciplinas WHERE id = :id")
    suspend fun apagarDisciplina(id: Long)

    @Insert
    suspend fun inserirAtividade(atividade: AtividadeBanco): Long

    @Update
    suspend fun atualizarAtividade(atividade: AtividadeBanco)

    @Query("DELETE FROM atividades WHERE id = :id")
    suspend fun apagarAtividade(id: Long)
}

@Database(
    entities = [DisciplinaBanco::class, AtividadeBanco::class],
    version = 2,
    exportSchema = false
)
abstract class BancoDoStudia : RoomDatabase() {

    abstract fun dados(): StudiaDao

    companion object {
        @Volatile
        private var instancia: BancoDoStudia? = null

        fun obter(contexto: Context): BancoDoStudia =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    contexto.applicationContext,
                    BancoDoStudia::class.java,
                    "studia.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instancia = it }
            }
    }
}

fun AtividadeBanco.paraAtividade(nomeDisciplina: String): Atividade =
    Atividade(
        disciplinaId = disciplinaId,
        nomeDisciplina = nomeDisciplina,
        titulo = titulo,
        tipo = tipo,
        descricao = descricao,
        dataEntrega = dataEntrega,
        foto = carregarFotoAtividade(caminhoFoto),
        caminhoFoto = caminhoFoto,
        id = id
    )

fun Atividade.paraBanco(): AtividadeBanco =
    AtividadeBanco(
        disciplinaId = disciplinaId,
        titulo = titulo,
        tipo = tipo,
        descricao = descricao,
        dataEntrega = dataEntrega,
        caminhoFoto = caminhoFoto,
        id = id
    )
