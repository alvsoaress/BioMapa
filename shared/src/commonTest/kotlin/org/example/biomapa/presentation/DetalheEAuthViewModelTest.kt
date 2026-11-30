package org.example.biomapa.presentation

import app.cash.turbine.test
import org.example.biomapa.domain.falha.FalhaDeDados
import org.example.biomapa.domain.model.ListaDePlantas
import org.example.biomapa.dubles.AuthRepositoryFalso
import org.example.biomapa.dubles.BOLDO
import org.example.biomapa.dubles.PlantaRepositoryFalso
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class DetalheEAuthViewModelTest {
    private val plantas = PlantaRepositoryFalso()

    @Test
    fun detalheCarregaAPlantaPeloId() =
        testeDeViewModel {
            DetalheViewModel(plantaId = 1, plantaRepository = plantas).estado.test {
                assertEquals(EstadoDoDetalhe.Carregando, awaitItem())
                assertEquals(EstadoDoDetalhe.Sucesso(BOLDO), awaitItem())
            }
        }

    @Test
    fun detalheDeIdInexistenteViraNaoEncontrada() =
        testeDeViewModel {
            DetalheViewModel(plantaId = 99, plantaRepository = plantas).estado.test {
                skipItems(1)
                assertEquals(EstadoDoDetalhe.NaoEncontrada, awaitItem())
            }
        }

    @Test
    fun detalheComFalhaMostraErroETentaDeNovo() =
        testeDeViewModel {
            plantas.respostaDaLista = { throw FalhaDeDados.RespostaInvalida() }
            val viewModel = DetalheViewModel(plantaId = 1, plantaRepository = plantas)
            viewModel.estado.test {
                skipItems(1)
                assertIs<EstadoDoDetalhe.Erro>(awaitItem())

                plantas.respostaDaLista = { ListaDePlantas(listOf(BOLDO)) }
                viewModel.tentarDeNovo()
                assertEquals(EstadoDoDetalhe.Carregando, awaitItem())
                assertEquals(EstadoDoDetalhe.Sucesso(BOLDO), awaitItem())
            }
        }

    @Test
    fun loginRecusadoMostraMensagemEContinuaNaTela() =
        testeDeViewModel {
            val auth = AuthRepositoryFalso(logado = false, falhaAoEntrar = FalhaDeDados.AutenticacaoRecusada())
            val viewModel =
                AuthViewModel(auth).apply {
                    alterarEmail("ana@ufrn.br")
                    alterarSenha("123456")
                }
            viewModel.enviar()
            testScheduler.advanceUntilIdle()

            val estado = viewModel.estado.value
            assertEquals("E-mail ou senha incorretos.", estado.erro)
            assertFalse(estado.autenticado)
            assertFalse(estado.carregando)
        }

    @Test
    fun loginAceitoMarcaComoAutenticado() =
        testeDeViewModel {
            val viewModel =
                AuthViewModel(AuthRepositoryFalso(logado = false)).apply {
                    alterarEmail("ana@ufrn.br")
                    alterarSenha("123456")
                }
            viewModel.enviar()
            testScheduler.advanceUntilIdle()
            assertTrue(viewModel.estado.value.autenticado)
        }
}
