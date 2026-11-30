package org.example.biomapa.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.example.biomapa.domain.falha.FalhaDeDados
import org.example.biomapa.domain.model.ListaDePlantas
import org.example.biomapa.domain.repository.AuthRepository
import org.example.biomapa.domain.repository.PlantaRepository
import org.example.biomapa.dubles.AuthRepositoryFalso
import org.example.biomapa.dubles.BOLDO
import org.example.biomapa.dubles.PlantaRepositoryFalso
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// Testes de interface no alvo desktop. Os elementos são encontrados pelo texto ou pela descrição, como o usuário os vê.
@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class TelasTest {
    // Dublês respondem na hora, e o Main de teste executa o viewModelScope sem esperar.
    private val plantas = PlantaRepositoryFalso(demoraMs = 0)
    private val auth = AuthRepositoryFalso()

    @BeforeTest
    fun trocarMain() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun restaurarMain() = Dispatchers.resetMain()

    // Largura de celular, para a Home usar o layout de uma coluna.
    @Composable
    private fun Celular(conteudo: @Composable () -> Unit) {
        BioMapaTheme(darkTheme = false) {
            Box(modifier = Modifier.width(400.dp).fillMaxHeight()) { conteudo() }
        }
    }

    @Composable
    private fun Home(viewModel: HomeViewModel = HomeViewModel(plantas, auth)) =
        HomeScreen(onCreatePlantClick = {}, onPlantClick = {}, onLogoutClick = {}, viewModel = viewModel)

    @Test
    fun homeMostraAsPlantasRecebidas() =
        runComposeUiTest {
            setContent { Celular { Home() } }
            onNodeWithText("Boldo").performScrollTo().assertExists()
            onNodeWithText("Erva-cidreira").performScrollTo().assertExists()
        }

    @Test
    fun homeVaziaConvidaARegistrarAPrimeiraPlanta() =
        runComposeUiTest {
            plantas.respostaDaLista = { ListaDePlantas(emptyList()) }
            setContent { Celular { Home() } }
            onNodeWithText("Nenhuma planta mapeada ainda").performScrollTo().assertExists()
        }

    @Test
    fun homeSemConexaoMostraErroETentarDeNovoTrazAsPlantas() =
        runComposeUiTest {
            plantas.respostaDaLista = { throw FalhaDeDados.SemConexao() }
            setContent { Celular { Home() } }
            onNodeWithText("Sem conexão").performScrollTo().assertExists()

            plantas.respostaDaLista = { ListaDePlantas(listOf(BOLDO)) }
            onNodeWithText("Tentar de novo").performScrollTo().performClick()
            onNodeWithText("Boldo").performScrollTo().assertExists()
        }

    @Test
    fun homeComRespostaInvalidaMostraMensagemDiferenteDaFaltaDeConexao() =
        runComposeUiTest {
            plantas.respostaDaLista = { throw FalhaDeDados.RespostaInvalida() }
            setContent { Celular { Home() } }
            onNodeWithText("O servidor respondeu com erro").performScrollTo().assertExists()
            onNodeWithText("Sem conexão").assertDoesNotExist()
        }

    @Test
    fun homeAvisaQuandoMostraACopiaLocal() =
        runComposeUiTest {
            plantas.respostaDaLista = { ListaDePlantas(listOf(BOLDO), desatualizada = true) }
            setContent { Celular { Home() } }
            onNodeWithText(AVISO_DESATUALIZADA).performScrollTo().assertExists()
        }

    @Test
    fun homeCarregandoTemDescricaoParaOLeitorDeTela() =
        runComposeUiTest {
            val viewModel = HomeViewModel(PlantaRepositoryFalso(demoraMs = Long.MAX_VALUE), auth)
            setContent { Celular { Home(viewModel) } }
            onNodeWithContentDescription("Carregando plantas").performScrollTo().assertExists()
        }

    @Test
    fun cadastroInvalidoMostraOErroDoCampoENaoDeixaSalvar() =
        runComposeUiTest {
            setContent { Celular { CreatePlantScreen(onPlantCreated = {}, onBack = {}, viewModel = CadastroViewModel(plantas, auth)) } }

            onNodeWithContentDescription("Nome da Planta (Popular ou Científico)").performTextInput("B")
            onNodeWithContentDescription("Nome da Planta (Popular ou Científico)").performTextClearance()

            onNodeWithText("Informe o nome da planta").assertExists()
            onNodeWithText("Salvar").performScrollTo().assertIsNotEnabled()
        }

    @Test
    fun cadastroValidoEnviaAPlantaEVolta() =
        runComposeUiTest {
            var voltou = false
            setContent {
                Celular { CreatePlantScreen(onPlantCreated = { voltou = true }, onBack = {}, viewModel = CadastroViewModel(plantas, auth)) }
            }

            onNodeWithContentDescription("Nome da Planta (Popular ou Científico)").performTextInput("Boldo")
            onNodeWithContentDescription("Referência da localização (Ex: Perto da Biblioteca)").performTextInput("Setor de Aulas II")
            onNodeWithText("Usar localização de teste").performScrollTo().performClick()
            onNodeWithContentDescription("Propriedades Médicas e Usos").performScrollTo().performTextInput("Digestiva")
            onNodeWithText("Salvar").performScrollTo().assertIsEnabled().performClick()
            waitForIdle()

            assertEquals("Boldo", plantas.cadastradas.single().nome)
            assertTrue(voltou)
        }

    @Test
    fun detalheComFalhaMostraErroComTentarDeNovo() =
        runComposeUiTest {
            plantas.respostaDaLista = { throw FalhaDeDados.SemConexao() }
            setContent { Celular { DetalhePlantaScreen(viewModel = DetalheViewModel(1, plantas), onBack = {}) } }
            onNodeWithText("Sem conexão").assertExists()
            onNodeWithText("Tentar de novo").assertExists()
        }

    @Test
    fun semSessaoOAppAbreNoLoginEEntrarLevaParaAHome() =
        runComposeUiTest {
            auth.logado = false
            startKoin {
                modules(
                    module {
                        single<PlantaRepository> { plantas }
                        single<AuthRepository> { auth }
                    },
                    org.example.biomapa.di.apresentacaoModule,
                )
            }
            try {
                setContent { Box(modifier = Modifier.width(400.dp).fillMaxHeight()) { App() } }

                onNodeWithContentDescription("E-mail acadêmico ou pessoal").performTextInput("teste@ufrn.edu.br")
                onNodeWithContentDescription("Senha (mínimo 6 caracteres)").performTextInput("123456")
                onNodeWithText("Entrar no BioMapa").performScrollTo().performClick()

                onNodeWithText("Boldo").performScrollTo().assertExists()
            } finally {
                stopKoin()
            }
        }

    @Test
    fun tocarNaPlantaDaHomeAbreODetalhe() =
        runComposeUiTest {
            startKoin {
                modules(
                    module {
                        single<PlantaRepository> { plantas }
                        single<AuthRepository> { auth }
                    },
                    org.example.biomapa.di.apresentacaoModule,
                )
            }
            try {
                setContent { Box(modifier = Modifier.width(400.dp).fillMaxHeight()) { App() } }

                onNodeWithText("Boldo").performScrollTo().performClick()

                onNodeWithText("Detalhes da planta").assertExists()
                onNodeWithText("Propriedades medicinais").assertExists()
            } finally {
                stopKoin()
            }
        }
}
