package org.example.biomapa.presentation

import app.cash.turbine.test
import org.example.biomapa.domain.falha.FalhaDeDados
import org.example.biomapa.domain.model.ListaDePlantas
import org.example.biomapa.dubles.AuthRepositoryFalso
import org.example.biomapa.dubles.BOLDO
import org.example.biomapa.dubles.CIDREIRA
import org.example.biomapa.dubles.PlantaRepositoryFalso
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class HomeViewModelTest {
    private val plantas = PlantaRepositoryFalso()
    private val auth = AuthRepositoryFalso()

    private fun criar() = HomeViewModel(plantas, auth)

    @Test
    fun carregandoDepoisSucessoComAsPlantasDoRepositorio() =
        testeDeViewModel {
            val viewModel = criar()
            viewModel.estado.test {
                assertEquals(EstadoDaLista.Carregando, awaitItem().lista)
                viewModel.carregar()
                assertEquals(EstadoDaLista.Sucesso(listOf(BOLDO, CIDREIRA)), awaitItem().lista)
            }
        }

    @Test
    fun listaVaziaViraEstadoVazio() =
        testeDeViewModel {
            plantas.respostaDaLista = { ListaDePlantas(emptyList()) }
            val viewModel = criar()
            viewModel.estado.test {
                assertEquals(EstadoDaLista.Carregando, awaitItem().lista)
                viewModel.carregar()
                assertEquals(EstadoDaLista.Vazio, awaitItem().lista)
            }
        }

    @Test
    fun semConexaoViraErroDeConexao() =
        testeDeViewModel {
            plantas.respostaDaLista = { throw FalhaDeDados.SemConexao() }
            val viewModel = criar()
            viewModel.estado.test {
                skipItems(1)
                viewModel.carregar()
                val lista = assertIs<EstadoDaLista.Erro>(awaitItem().lista)
                assertEquals(TipoDeErro.SEM_CONEXAO, lista.erro.tipo)
            }
        }

    @Test
    fun respostaInvalidaViraErroComMensagemPropria() =
        testeDeViewModel {
            plantas.respostaDaLista = { throw FalhaDeDados.RespostaInvalida() }
            val viewModel = criar()
            viewModel.estado.test {
                skipItems(1)
                viewModel.carregar()
                val lista = assertIs<EstadoDaLista.Erro>(awaitItem().lista)
                assertEquals(TipoDeErro.RESPOSTA_INVALIDA, lista.erro.tipo)
                assertTrue(lista.erro.mensagem != FalhaDeDados.SemConexao().paraErroDaTela().mensagem)
            }
        }

    @Test
    fun tentarDeNovoDepoisDoErroPassaPorCarregandoEMostraAsPlantas() =
        testeDeViewModel {
            plantas.respostaDaLista = { throw FalhaDeDados.SemConexao() }
            val viewModel = criar()
            viewModel.estado.test {
                skipItems(1)
                viewModel.carregar()
                assertIs<EstadoDaLista.Erro>(awaitItem().lista)

                plantas.respostaDaLista = { ListaDePlantas(listOf(BOLDO)) }
                viewModel.tentarDeNovo()
                assertEquals(EstadoDaLista.Carregando, awaitItem().lista)
                assertEquals(EstadoDaLista.Sucesso(listOf(BOLDO)), awaitItem().lista)
            }
        }

    @Test
    fun copiaLocalChegaMarcadaComoDesatualizada() =
        testeDeViewModel {
            plantas.respostaDaLista = { ListaDePlantas(listOf(BOLDO), desatualizada = true) }
            val viewModel = criar()
            viewModel.estado.test {
                skipItems(1)
                viewModel.carregar()
                val lista = assertIs<EstadoDaLista.Sucesso>(awaitItem().lista)
                assertTrue(lista.desatualizada)
            }
        }

    @Test
    fun buscaFiltraAsPlantasVisiveis() =
        testeDeViewModel {
            val viewModel = criar()
            viewModel.estado.test {
                skipItems(1)
                viewModel.carregar()
                skipItems(1)
                viewModel.alterarBusca("calmante")
                assertEquals(listOf(CIDREIRA), awaitItem().plantasVisiveis)
            }
        }

    @Test
    fun sairEncerraASessaoEAvisaATela() =
        testeDeViewModel {
            var avisada = false
            criar().sair { avisada = true }
            testScheduler.advanceUntilIdle()
            assertTrue(auth.saiu)
            assertTrue(avisada)
        }
}
