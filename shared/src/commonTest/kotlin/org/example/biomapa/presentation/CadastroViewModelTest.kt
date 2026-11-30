package org.example.biomapa.presentation

import app.cash.turbine.test
import org.example.biomapa.domain.falha.FalhaDeDados
import org.example.biomapa.dubles.AuthRepositoryFalso
import org.example.biomapa.dubles.PlantaRepositoryFalso
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class CadastroViewModelTest {
    private val plantas = PlantaRepositoryFalso()
    private val auth = AuthRepositoryFalso()

    private fun criarPreenchido() =
        CadastroViewModel(plantas, auth).apply {
            alterarNome("Boldo")
            alterarLocalizacao("Setor de Aulas II")
            escolherPosicao(-5.84, -35.19)
            alterarPropriedades("Digestiva")
        }

    @Test
    fun formularioInvalidoNaoChamaORepositorioEMostraOsErros() =
        testeDeViewModel {
            val viewModel = CadastroViewModel(plantas, auth)
            viewModel.salvar()
            testScheduler.advanceUntilIdle()

            val estado = viewModel.estado.value
            assertTrue(plantas.cadastradas.isEmpty())
            assertEquals("Informe o nome da planta", estado.erroNome)
            assertFalse(estado.podeSalvar)
        }

    @Test
    fun salvarValidoPassaPorSalvandoEEnviaAPlanta() =
        testeDeViewModel {
            val viewModel = criarPreenchido()
            viewModel.estado.test {
                assertTrue(awaitItem().podeSalvar)
                viewModel.salvar()
                assertTrue(awaitItem().salvando)
                val depois = awaitItem()
                assertTrue(depois.salva)
                assertFalse(depois.salvando)
            }
            assertEquals("Boldo", plantas.cadastradas.single().nome)
            assertEquals("u1", plantas.cadastradas.single().userId)
        }

    @Test
    fun falhaAoSalvarMantemOsDadosEMostraUmAviso() =
        testeDeViewModel {
            plantas.falhaAoCadastrar = FalhaDeDados.SemConexao()
            val viewModel = criarPreenchido()
            viewModel.estado.test {
                skipItems(1)
                viewModel.salvar()
                skipItems(1)
                val depois = awaitItem()
                assertFalse(depois.salva)
                assertEquals("Boldo", depois.nome)
                assertNotNull(depois.aviso)
            }
        }
}
