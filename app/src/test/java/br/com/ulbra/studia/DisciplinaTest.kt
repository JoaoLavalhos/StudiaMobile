package br.com.ulbra.studia

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DisciplinaTest {

    @Test
    fun nomeVazioMostraErro() {
        assertEquals(
            "Digite o nome da disciplina.",
            validarNomeDisciplina("", emptyList())
        )
    }

    @Test
    fun nomeRepetidoMostraErro() {
        assertEquals(
            "Essa disciplina já foi cadastrada.",
            validarNomeDisciplina("mobile", listOf("Mobile"))
        )
    }

    @Test
    fun nomeValidoNaoMostraErro() {
        assertNull(validarNomeDisciplina("Programação Mobile", emptyList()))
    }

    @Test
    fun resumoMudaConformeQuantidade() {
        assertEquals("Nenhuma disciplina ainda", resumoDisciplinas(0))
        assertEquals("1 disciplina cadastrada", resumoDisciplinas(1))
        assertEquals("2 disciplinas cadastradas", resumoDisciplinas(2))
    }
}
