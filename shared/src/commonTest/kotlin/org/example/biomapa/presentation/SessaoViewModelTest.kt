package org.example.biomapa.presentation

import app.cash.turbine.test
import org.example.biomapa.dubles.AuthRepositoryFalso
import kotlin.test.Test
import kotlin.test.assertEquals

class SessaoViewModelTest {
    @Test
    fun comSessaoSalvaVaiParaAHome() =
        testeDeViewModel {
            SessaoViewModel(AuthRepositoryFalso(logado = true)).estado.test {
                assertEquals(EstadoDaSessao.Verificando, awaitItem())
                assertEquals(EstadoDaSessao.Logado, awaitItem())
            }
        }

    @Test
    fun semSessaoVaiParaOLogin() =
        testeDeViewModel {
            SessaoViewModel(AuthRepositoryFalso(logado = false)).estado.test {
                assertEquals(EstadoDaSessao.Verificando, awaitItem())
                assertEquals(EstadoDaSessao.Deslogado, awaitItem())
            }
        }
}
