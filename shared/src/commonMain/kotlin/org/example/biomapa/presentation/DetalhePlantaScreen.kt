@file:Suppress("SpellCheckingInspection")

package org.example.biomapa.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.example.biomapa.domain.model.Planta
import org.jetbrains.compose.ui.tooling.preview.Preview
import kotlin.math.roundToInt

@Composable
fun DetalhePlantaScreen(
    viewModel: DetalheViewModel,
    onBack: () -> Unit,
    actions: @Composable () -> Unit = {},
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    DetalhePlantaContent(estado = estado, onBack = onBack, onTentarDeNovo = viewModel::tentarDeNovo, actions = actions)
}

@Composable
fun DetalhePlantaContent(
    estado: EstadoDoDetalhe,
    onBack: () -> Unit,
    onTentarDeNovo: () -> Unit,
    actions: @Composable () -> Unit = {},
) {
    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
        BarraDoDetalhe(onBack = onBack, actions = actions)
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            when (estado) {
                EstadoDoDetalhe.Carregando -> EstadoCarregando()
                EstadoDoDetalhe.NaoEncontrada -> EstadoNaoEncontrada(onBack = onBack)
                is EstadoDoDetalhe.Erro ->
                    CartaoDeErro(
                        erro = estado.erro,
                        onTentarDeNovo = onTentarDeNovo,
                        modifier = Modifier.widthIn(max = LarguraMaximaConteudo).padding(24.dp),
                    )
                is EstadoDoDetalhe.Sucesso -> ConteudoDaPlanta(planta = estado.planta)
            }
        }
    }
}

@Composable
private fun BarraDoDetalhe(
    onBack: () -> Unit,
    actions: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BotaoRedondo(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Voltar",
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = "Detalhes da planta",
            modifier = Modifier.weight(1f).semantics { heading() },
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        actions()
    }
}

@Composable
private fun EstadoCarregando() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Box(
            modifier =
                Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(26.dp).semantics { contentDescription = "Carregando planta" },
                strokeWidth = 3.dp,
            )
        }
        Text(
            text = "Carregando descoberta…",
            modifier = Modifier.clearAndSetSemantics {},
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun EstadoNaoEncontrada(onBack: () -> Unit) {
    Column(
        modifier = Modifier.widthIn(max = LarguraMaximaConteudo).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Outlined.SearchOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(34.dp),
            )
        }
        Text(
            text = "Planta não encontrada.",
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "O link pode estar incompleto ou este registro foi removido da comunidade.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(4.dp))
        BotaoPrincipal(onClick = onBack) {
            ConteudoBotao("Voltar para a Home", Icons.AutoMirrored.Filled.ArrowBack)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConteudoDaPlanta(planta: Planta) {
    val etiquetas = etiquetasDaPlanta(planta.propriedadesMedicas)
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CapaDaPlanta(planta = planta)
        Column(
            modifier =
                Modifier
                    .widthIn(max = LarguraMaximaConteudo)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (etiquetas.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    etiquetas.forEachIndexed { indice, etiqueta ->
                        ChipPropriedade(texto = etiqueta, destaque = indice == 0)
                    }
                }
            }
            Text(
                text = "Propriedades medicinais",
                modifier = Modifier.padding(top = 6.dp).semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = planta.propriedadesMedicas,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            )
            OndeEncontrar(planta = planta)
        }
    }
}

// Capa verde no lugar da foto (a foto ainda não é enviada no cadastro).
@Composable
private fun CapaDaPlanta(planta: Planta) {
    val extras = LocalBioMapaColors.current
    val textoCapa = Color.White
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF2B7A55), Color(0xFF0C3A24)))),
    ) {
        Icon(
            imageVector = Icons.Default.Eco,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.08f),
            modifier = Modifier.align(Alignment.TopEnd).offset(x = 40.dp, y = (-20).dp).size(260.dp),
        )
        Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 22.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.25f)) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Default.Eco, contentDescription = null, tint = extras.lima, modifier = Modifier.size(12.dp))
                    TextoMono(texto = "PLANTA MEDICINAL", cor = textoCapa, espacamento = MaterialTheme.typography.labelSmall.letterSpacing)
                }
            }
            Text(
                text = planta.nome,
                style = MaterialTheme.typography.headlineLarge,
                color = textoCapa,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    Icons.Outlined.Place,
                    contentDescription = null,
                    tint = textoCapa.copy(alpha = 0.85f),
                    modifier = Modifier.padding(top = 2.dp).size(16.dp),
                )
                Text(
                    text = "Local: ${planta.localizacao}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = textoCapa.copy(alpha = 0.9f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun OndeEncontrar(planta: Planta) {
    val latitude = planta.latitude
    val longitude = planta.longitude
    if (latitude == null || longitude == null) return

    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Onde encontrar",
            modifier = Modifier.weight(1f).semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
        )
        TextoMono(texto = "${formatarCoordenada(latitude)}, ${formatarCoordenada(longitude)}")
    }
    PlantMapCard(
        plantas = listOf(planta),
        onPlantClick = {},
        modifier = Modifier.fillMaxWidth().height(220.dp),
        mostrarMinhaLocalizacao = false,
    )
}

private const val CasasDecimais = 10_000.0

// Quatro casas decimais, sem depender de String.format (indisponível no código comum).
internal fun formatarCoordenada(valor: Double): String {
    val arredondado = (valor * CasasDecimais).roundToInt() / CasasDecimais
    val texto = arredondado.toString()
    val partes = texto.split('.')
    val decimais = partes.getOrElse(1) { "" }.padEnd(4, '0').take(4)
    return "${partes[0]}.$decimais"
}

@Preview
@Composable
fun DetalhePlantaScreenPreview() {
    BioMapaTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            DetalhePlantaContent(
                estado =
                    EstadoDoDetalhe.Sucesso(
                        Planta(
                        id = 1,
                        userId = PREVIEW_USER_ID,
                        nome = "Erva-cidreira",
                        localizacao = "Jardim da Biblioteca Central Zila Mamede",
                        latitude = -5.8391,
                        longitude = -35.2013,
                        propriedadesMedicas =
                            "Folhas aromáticas usadas em chá como calmante leve, para aliviar ansiedade, " +
                                "insônia e desconforto estomacal. Também empregada como digestiva.",
                    ),
                    ),
                onBack = {},
                onTentarDeNovo = {},
            )
        }
    }
}
