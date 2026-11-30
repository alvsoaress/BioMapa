@file:Suppress("SpellCheckingInspection")

package org.example.biomapa.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable
import org.example.biomapa.domain.model.Planta
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Serializable
object AuthRoute

@Serializable
object HomeRoute

@Serializable
object CreatePlantRoute

@Serializable
data class DetalhePlantaRoute(val plantaId: Int)

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

@Composable
fun App(sessaoViewModel: SessaoViewModel = koinViewModel()) {
    var themeMode by remember { mutableStateOf(ThemeMode.SYSTEM) }

    val isDarkTheme =
        when (themeMode) {
            ThemeMode.SYSTEM -> isSystemInDarkTheme()
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }

    BioMapaTheme(darkTheme = isDarkTheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            // O botão de tema vai no cabeçalho de cada tela, para não cobrir conteúdo.
            val themeToggle: @Composable () -> Unit = {
                ThemeToggleButton(
                    themeMode = themeMode,
                    onToggle = {
                        themeMode =
                            when (themeMode) {
                                ThemeMode.SYSTEM -> ThemeMode.LIGHT
                                ThemeMode.LIGHT -> ThemeMode.DARK
                                ThemeMode.DARK -> ThemeMode.SYSTEM
                            }
                    },
                )
            }

            Box(modifier = Modifier.fillMaxSize()) {
                // Enquanto a sessão salva é restaurada, um indicador; depois, quem decide a tela é a navegação.
                val sessao by sessaoViewModel.estado.collectAsStateWithLifecycle()
                val destinoInicial: Any =
                    when (sessao) {
                        EstadoDaSessao.Verificando -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                IndicadorDeCarregamento(texto = "Abrindo o BioMapa")
                            }
                            return@Box
                        }
                        EstadoDaSessao.Logado -> HomeRoute
                        EstadoDaSessao.Deslogado -> AuthRoute
                    }

                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = destinoInicial,
                ) {
                    composable<AuthRoute> {
                        AuthScreen(
                            onAuthSuccess = {
                                navController.navigate(HomeRoute) {
                                    popUpTo(AuthRoute) { inclusive = true }
                                }
                            },
                            actions = themeToggle,
                        )
                    }

                    composable<HomeRoute> {
                        HomeScreen(
                            onCreatePlantClick = {
                                navController.navigate(CreatePlantRoute)
                            },
                            onPlantClick = { plantaId ->
                                navController.navigate(DetalhePlantaRoute(plantaId))
                            },
                            onLogoutClick = {
                                navController.navigate(AuthRoute) {
                                    popUpTo(HomeRoute) { inclusive = true }
                                }
                            },
                            actions = themeToggle,
                        )
                    }

                    composable<CreatePlantRoute> {
                        CreatePlantScreen(
                            onPlantCreated = {
                                navController.popBackStack()
                            },
                            onBack = {
                                navController.popBackStack()
                            },
                            actions = themeToggle,
                        )
                    }

                    composable<DetalhePlantaRoute>(
                        deepLinks = listOf(navDeepLink<DetalhePlantaRoute>(basePath = "biomapa://planta")),
                    ) { backStackEntry ->
                        val route = backStackEntry.toRoute<DetalhePlantaRoute>()
                        DetalhePlantaScreen(
                            viewModel = koinViewModel<DetalheViewModel> { parametersOf(route.plantaId) },
                            onBack = { navController.popBackStack() },
                            actions = themeToggle,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeToggleButton(
    themeMode: ThemeMode,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (icon, description) =
        when (themeMode) {
            ThemeMode.SYSTEM -> Icons.Outlined.BrightnessAuto to "Alternar tema. Atual: automático, do sistema"
            ThemeMode.LIGHT -> Icons.Outlined.LightMode to "Alternar tema. Atual: claro"
            ThemeMode.DARK -> Icons.Outlined.DarkMode to "Alternar tema. Atual: escuro"
        }

    BotaoRedondo(onClick = onToggle, modifier = modifier) {
        Icon(imageVector = icon, contentDescription = description, modifier = Modifier.size(22.dp))
    }
}

// Botão circular branco com borda fina, usado no tema e no "voltar".
@Composable
fun BotaoRedondo(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.size(52.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 1.dp,
    ) {
        Box(contentAlignment = Alignment.Center) { content() }
    }
}

@Composable
fun HomeScreen(
    onCreatePlantClick: () -> Unit,
    onPlantClick: (Int) -> Unit,
    onLogoutClick: () -> Unit,
    actions: @Composable () -> Unit = {},
    viewModel: HomeViewModel = koinViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    // Roda ao entrar na Home e ao voltar do cadastro, para a planta nova aparecer.
    LaunchedEffect(viewModel) { viewModel.carregar() }

    HomeContent(
        estado = estado,
        onBuscaChange = viewModel::alterarBusca,
        onTentarDeNovo = viewModel::tentarDeNovo,
        onCreatePlantClick = onCreatePlantClick,
        onPlantClick = onPlantClick,
        onLogoutClick = { viewModel.sair(aoSair = onLogoutClick) },
        actions = actions,
    )
}

@Composable
fun HomeContent(
    estado: HomeEstado,
    onBuscaChange: (String) -> Unit,
    onTentarDeNovo: () -> Unit,
    onCreatePlantClick: () -> Unit,
    onPlantClick: (Int) -> Unit,
    onLogoutClick: () -> Unit,
    actions: @Composable () -> Unit = {},
) {
    val busca = estado.busca
    val plantasVisiveis = estado.plantasVisiveis
    val totalDePlantas = (estado.lista as? EstadoDaLista.Sucesso)?.plantas?.size ?: 0

    // O layout depende da largura da janela, não da orientação nem do tipo de aparelho.
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        if (maxWidth < LarguraMinimaMedia) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                HomeHeader(actions = actions)
                HomeIntro()
                PlantMapCard(
                    plantas = plantasVisiveis,
                    onPlantClick = onPlantClick,
                    modifier = Modifier.fillMaxWidth().height(340.dp),
                )
                CampoBusca(busca = busca, onBuscaChange = onBuscaChange)
                BotaoPrincipal(onClick = onCreatePlantClick, modifier = Modifier.fillMaxWidth()) {
                    ConteudoBotao("Registrar Nova Planta", Icons.Default.Add)
                }
                BotaoSecundario(onClick = onLogoutClick, modifier = Modifier.fillMaxWidth()) {
                    ConteudoBotao("Sair da conta", Icons.AutoMirrored.Outlined.Logout)
                }
                Spacer(modifier = Modifier.height(4.dp))
                PlantListTitle(quantidade = plantasVisiveis.size)
                SecaoDaLista(
                    lista = estado.lista,
                    busca = busca,
                    plantasVisiveis = plantasVisiveis,
                    onTentarDeNovo = onTentarDeNovo,
                    onPlantClick = onPlantClick,
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(28.dp),
            ) {
                PlantMapCard(
                    plantas = plantasVisiveis,
                    onPlantClick = onPlantClick,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    item { MarcaCompacta(actions = actions) }
                    item { HomeHeader(actions = {}) }
                    item { HomeIntro() }
                    item { CampoBusca(busca = busca, onBuscaChange = onBuscaChange) }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            BotaoPrincipal(onClick = onCreatePlantClick, modifier = Modifier.weight(1f)) {
                                ConteudoBotao("Registrar Nova Planta", Icons.Default.Add)
                            }
                            BotaoSecundario(onClick = onLogoutClick, modifier = Modifier.weight(1f)) {
                                ConteudoBotao("Sair da conta", Icons.AutoMirrored.Outlined.Logout)
                            }
                        }
                    }
                    item { PlantListTitle(quantidade = plantasVisiveis.size) }
                    item {
                        SecaoDaLista(
                            lista = estado.lista,
                            busca = busca,
                            plantasVisiveis = plantasVisiveis,
                            onTentarDeNovo = onTentarDeNovo,
                            onPlantClick = onPlantClick,
                        )
                    }
                    if (plantasVisiveis.isNotEmpty()) {
                        item { DicaDoMapa() }
                    }
                    item { RodapeTelaLarga(quantidade = totalDePlantas) }
                }
            }
        }
    }
}

// Um ramo por estado, sem else: um estado novo em EstadoDaLista deixa de compilar até ser tratado aqui.
@Composable
private fun SecaoDaLista(
    lista: EstadoDaLista,
    busca: String,
    plantasVisiveis: List<Planta>,
    onTentarDeNovo: () -> Unit,
    onPlantClick: (Int) -> Unit,
) {
    when (lista) {
        EstadoDaLista.Carregando -> IndicadorDeCarregamento(texto = "Carregando plantas")
        EstadoDaLista.Vazio -> EmptyPlantList(busca = "")
        is EstadoDaLista.Erro -> CartaoDeErro(erro = lista.erro, onTentarDeNovo = onTentarDeNovo)
        is EstadoDaLista.Sucesso ->
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (lista.desatualizada) {
                    FaixaDeStatus(texto = AVISO_DESATUALIZADA, erro = true)
                }
                if (plantasVisiveis.isEmpty()) {
                    EmptyPlantList(busca = busca)
                }
                plantasVisiveis.forEach { planta ->
                    PlantListItem(planta = planta, onPlantClick = onPlantClick)
                }
            }
    }
}

internal const val AVISO_DESATUALIZADA =
    "Sem conexão: mostrando a última lista salva no aparelho. Ela pode estar desatualizada."

@Composable
private fun MarcaCompacta(actions: @Composable () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        BioMapaLogo(tamanho = 48.dp)
        Spacer(modifier = Modifier.width(12.dp))
        NomeDaMarca(modifier = Modifier.weight(1f), estilo = MaterialTheme.typography.headlineSmall)
        actions()
    }
}

@Composable
private fun CampoBusca(
    busca: String,
    onBuscaChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = busca,
        onValueChange = onBuscaChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Buscar planta ou propriedade") },
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
        trailingIcon =
            if (busca.isNotEmpty()) {
                {
                    IconButton(onClick = { onBuscaChange("") }) {
                        Icon(Icons.Outlined.Close, contentDescription = "Limpar busca")
                    }
                }
            } else {
                null
            },
        singleLine = true,
        shape = MaterialTheme.shapes.large,
        textStyle = MaterialTheme.typography.bodyLarge,
        colors =
            OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unfocusedPlaceholderColor = MaterialTheme.colorScheme.outline,
                focusedPlaceholderColor = MaterialTheme.colorScheme.outline,
            ),
    )
}

@Composable
private fun PlantListTitle(quantidade: Int) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "Plantas mapeadas",
            modifier = Modifier.weight(1f).semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        TextoMono(texto = if (quantidade == 1) "1 registro" else "$quantidade registros")
    }
}

@Composable
private fun EmptyPlantList(busca: String) {
    if (busca.isBlank()) {
        CartaoEstadoVazio(
            titulo = "Nenhuma planta mapeada ainda",
            texto = "Que tal ser a primeira pessoa a registrar uma descoberta no campus? Toque em \"Registrar Nova Planta\".",
        )
    } else {
        CartaoEstadoVazio(
            titulo = "Nenhuma planta encontrada",
            texto = "Nada corresponde a \"${busca.trim()}\". Tente outro nome, local ou propriedade.",
        )
    }
}

@Composable
private fun HomeHeader(actions: @Composable () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Sobretitulo(texto = "Campus UFRN · Natal")
            Text(
                text =
                    buildAnnotatedString {
                        append("Olá, ")
                        withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) { append("Explorador!") }
                        append(" 👋")
                    },
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() },
            )
        }
        actions()
    }
}

@Composable
private fun HomeIntro() {
    Text(
        text = "O BioMapa é feito pela nossa comunidade. Cadastre as plantas que você encontrar no campus, descreva suas propriedades medicinais e ajude a mapear a nossa flora!",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun DicaDoMapa() {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.tertiaryContainer)
                .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            Icons.Outlined.Lightbulb,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = "Toque em um pino do mapa para abrir o registro completo da planta.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
        )
    }
}

@Composable
private fun RodapeTelaLarga(quantidade: Int) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        TextoMono(texto = "OPENSTREETMAP © CONTRIBUIDORES", modifier = Modifier.weight(1f), cor = MaterialTheme.colorScheme.outline)
        TextoMono(texto = "$quantidade REGISTROS · UFRN", cor = MaterialTheme.colorScheme.outline)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlantListItem(
    planta: Planta,
    onPlantClick: (Int) -> Unit,
) {
    val etiquetas = etiquetasDaPlanta(planta.propriedadesMedicas)
    Surface(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.extraLarge)
                .clickable(
                    enabled = planta.id != null,
                    onClickLabel = "Ver detalhes",
                    role = Role.Button,
                ) { planta.id?.let(onPlantClick) },
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            MiniaturaFolha(tamanho = 84.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = planta.nome,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(
                        Icons.Outlined.Place,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(top = 2.dp).size(14.dp),
                    )
                    Text(
                        text = planta.localizacao,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (etiquetas.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier.padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        etiquetas.forEachIndexed { indice, etiqueta ->
                            ChipPropriedade(texto = etiqueta, destaque = indice == 0)
                        }
                    }
                }
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
            )
        }
    }
}

internal val PlantasDeExemplo =
    listOf(
        Planta(
            id = 1,
            userId = PREVIEW_USER_ID,
            nome = "Boldo",
            localizacao = "Próximo ao Setor de Aulas II",
            latitude = -5.8405,
            longitude = -35.1990,
            propriedadesMedicas = "Auxilia na digestão. Uso popular em chás.",
        ),
        Planta(
            id = 2,
            userId = PREVIEW_USER_ID,
            nome = "Erva-cidreira",
            localizacao = "Jardim da Biblioteca Central Zila Mamede",
            latitude = -5.8390,
            longitude = -35.2010,
            propriedadesMedicas = "Calmante leve.",
        ),
        Planta(
            id = 3,
            userId = PREVIEW_USER_ID,
            nome = "Aroeira-vermelha",
            localizacao = "Canteiro em frente ao Restaurante Universitário",
            latitude = -5.8412,
            longitude = -35.2003,
            propriedadesMedicas = "Anti-inflamatória e cicatrizante.",
        ),
    )

@Preview
@Composable
fun HomeContentPreview() {
    BioMapaTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            HomeContent(
                estado = HomeEstado(lista = EstadoDaLista.Sucesso(PlantasDeExemplo)),
                onBuscaChange = {},
                onTentarDeNovo = {},
                onCreatePlantClick = {},
                onPlantClick = {},
                onLogoutClick = {},
            )
        }
    }
}

@Preview
@Composable
fun HomeContentVaziaPreview() {
    BioMapaTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            HomeContent(
                estado = HomeEstado(lista = EstadoDaLista.Vazio),
                onBuscaChange = {},
                onTentarDeNovo = {},
                onCreatePlantClick = {},
                onPlantClick = {},
                onLogoutClick = {},
            )
        }
    }
}
