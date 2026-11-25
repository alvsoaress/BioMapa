package org.example.biomapa.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import org.example.biomapa.domain.model.Planta

@Composable
actual fun PlantMapCard(
    plantas: List<Planta>,
    onPlantClick: (Int) -> Unit,
    modifier: Modifier,
    mostrarMinhaLocalizacao: Boolean,
) {
    FallbackPlantMapCard(
        plantas = plantas,
        onPlantClick = onPlantClick,
        modifier = modifier,
        mostrarMinhaLocalizacao = mostrarMinhaLocalizacao,
    )
}

// Mapa ilustrado do campus (quadras, ruas e áreas verdes), usado onde não há osmdroid.
@Composable
internal fun FallbackPlantMapCard(
    plantas: List<Planta>,
    onPlantClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Mapa do campus",
    mostrarMinhaLocalizacao: Boolean = true,
) {
    val extras = LocalBioMapaColors.current
    val corMarcador = MaterialTheme.colorScheme.primary
    val corContorno = MaterialTheme.colorScheme.surface
    val corVoce = MaterialTheme.colorScheme.primary
    val visiveis = plantas.take(MaximoDeMarcadores)

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        color = extras.mapa,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 4.dp,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .clip(MaterialTheme.shapes.extraLarge)
                        .background(extras.mapa)
                        .pointerInput(visiveis) {
                            detectTapGestures { tap ->
                                // Raio de 24dp: alvo de toque de 48x48dp em volta de cada marcador.
                                val threshold = MarkerTouchRadius.toPx()
                                val maisPerto =
                                    visiveis
                                        .filter { it.id != null }
                                        .map { it to (tap - markerOffsetFor(it, visiveis, size.width.toFloat(), size.height.toFloat())).getDistance() }
                                        .filter { it.second < threshold }
                                        .minByOrNull { it.second }
                                maisPerto?.first?.id?.let(onPlantClick)
                            }
                        },
            ) {
                desenharCampus(extras)

                if (mostrarMinhaLocalizacao) {
                    val voce = Offset(size.width * 0.5f, size.height * 0.55f)
                    drawCircle(corVoce.copy(alpha = 0.16f), radius = 30.dp.toPx(), center = voce)
                    drawCircle(corVoce.copy(alpha = 0.35f), radius = 30.dp.toPx(), center = voce, style = Stroke(1.dp.toPx()))
                    drawCircle(corContorno, radius = 9.dp.toPx(), center = voce)
                    drawCircle(corVoce, radius = 6.dp.toPx(), center = voce)
                }

                visiveis.forEach { planta ->
                    desenharMarcador(markerOffsetFor(planta, visiveis, size.width, size.height), corMarcador, corContorno)
                }
            }

            Surface(
                modifier = Modifier.align(Alignment.TopStart).padding(14.dp),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Text(text = title, style = MaterialTheme.typography.titleLarge)
                    TextoMono(
                        texto = if (plantas.size == 1) "1 planta marcada" else "${plantas.size} plantas marcadas",
                    )
                }
            }

            if (mostrarMinhaLocalizacao) {
                MapLegend(
                    modifier = Modifier.align(Alignment.BottomStart).padding(14.dp),
                    corVoce = corVoce,
                    corPlanta = corMarcador,
                )
            }
        }
    }
}

private fun DrawScope.desenharCampus(extras: BioMapaExtraColors) {
    val w = size.width
    val h = size.height
    val quadra = CornerRadius(10.dp.toPx())

    // Áreas verdes ao fundo.
    drawCircle(extras.mapaVerde, radius = w * 0.22f, center = Offset(w * 0.12f, h * 0.18f))
    drawCircle(extras.mapaVerde, radius = w * 0.3f, center = Offset(w * 0.9f, h * 0.88f))

    // Quadras em grade irregular.
    val colunas = listOf(0.05f to 0.22f, 0.32f to 0.58f, 0.66f to 0.92f)
    val linhas = listOf(0.08f to 0.24f, 0.32f to 0.48f, 0.56f to 0.7f, 0.78f to 0.94f)
    colunas.forEach { (x0, x1) ->
        linhas.forEach { (y0, y1) ->
            drawRoundRect(
                color = extras.mapaQuadra,
                topLeft = Offset(w * x0, h * y0),
                size = Size(w * (x1 - x0), h * (y1 - y0)),
                cornerRadius = quadra,
            )
        }
    }

    // Ruas principais e caminhos tracejados.
    val rua = 10.dp.toPx()
    drawLine(extras.mapaRua, Offset(0f, h * 0.28f), Offset(w, h * 0.27f), strokeWidth = rua)
    drawLine(extras.mapaRua, Offset(0f, h * 0.52f), Offset(w, h * 0.53f), strokeWidth = rua)
    drawLine(extras.mapaRua, Offset(w * 0.27f, 0f), Offset(w * 0.28f, h), strokeWidth = rua)
    drawLine(extras.mapaRua, Offset(w * 0.62f, 0f), Offset(w * 0.6f, h), strokeWidth = rua)
    val tracejado = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()))
    drawLine(extras.mapaRua, Offset(0f, h * 0.74f), Offset(w, h * 0.74f), strokeWidth = 2.dp.toPx(), pathEffect = tracejado)
    drawLine(extras.mapaRua, Offset(w * 0.45f, 0f), Offset(w * 0.45f, h), strokeWidth = 2.dp.toPx(), pathEffect = tracejado)
}

private fun DrawScope.desenharMarcador(
    centro: Offset,
    cor: Color,
    contorno: Color,
) {
    drawCircle(Color.Black.copy(alpha = 0.18f), radius = 20.dp.toPx(), center = centro + Offset(0f, 2.dp.toPx()))
    drawCircle(contorno, radius = 20.dp.toPx(), center = centro)
    drawCircle(cor, radius = 17.dp.toPx(), center = centro)
    val folha = 6.dp.toPx()
    rotate(degrees = -45f, pivot = centro) {
        drawOval(
            color = contorno,
            topLeft = Offset(centro.x - folha * 0.6f, centro.y - folha),
            size = Size(folha * 1.2f, folha * 2f),
            style = Stroke(1.6.dp.toPx()),
        )
    }
}

@Composable
private fun MapLegend(
    corVoce: Color,
    corPlanta: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LegendItem(color = corVoce, label = "Você", tamanho = 8)
            LegendItem(color = corPlanta, label = "Planta", tamanho = 14)
        }
    }
}

@Composable
private fun LegendItem(
    color: Color,
    label: String,
    tamanho: Int,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(tamanho.dp)
                    .clip(CircleShape)
                    .background(color),
        )
        TextoMono(texto = label, cor = MaterialTheme.colorScheme.onSurface)
    }
}

private val MarkerTouchRadius = 24.dp
private const val MaximoDeMarcadores = 12
private const val MargemDoMapa = 0.12f

// Plantas com coordenadas são espalhadas proporcionalmente dentro da área que elas ocupam
// (o campus inteiro cabe em poucas centenas de metros). Sem coordenadas, a posição sai do nome.
private fun markerOffsetFor(
    planta: Planta,
    todas: List<Planta>,
    width: Float,
    height: Float,
): Offset {
    val latitude = planta.latitude
    val longitude = planta.longitude
    val comCoordenadas = todas.filter { it.latitude != null && it.longitude != null }
    if (latitude != null && longitude != null && comCoordenadas.size > 1) {
        val minLat = comCoordenadas.minOf { it.latitude!! }
        val maxLat = comCoordenadas.maxOf { it.latitude!! }
        val minLon = comCoordenadas.minOf { it.longitude!! }
        val maxLon = comCoordenadas.maxOf { it.longitude!! }
        val x = proporcao(longitude, minLon, maxLon)
        val y = 1f - proporcao(latitude, minLat, maxLat)
        return Offset(width * escalar(x), height * escalar(y))
    }
    if (latitude != null && longitude != null) {
        return Offset(width * 0.5f, height * 0.42f)
    }

    val seed = "${planta.nome}-${planta.localizacao}".hashCode().let { if (it == Int.MIN_VALUE) 0 else kotlin.math.abs(it) }
    val x = 0.12f + ((seed % 760) / 1000f)
    val y = 0.16f + (((seed / 1000) % 680) / 1000f)
    return Offset(width * x, height * y)
}

private fun proporcao(
    valor: Double,
    minimo: Double,
    maximo: Double,
): Float = if (maximo - minimo < 1e-9) 0.5f else ((valor - minimo) / (maximo - minimo)).toFloat()

private fun escalar(p: Float): Float = MargemDoMapa + p * (1f - 2 * MargemDoMapa)
