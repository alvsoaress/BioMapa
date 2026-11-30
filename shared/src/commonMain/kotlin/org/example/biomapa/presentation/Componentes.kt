@file:Suppress("SpellCheckingInspection")

package org.example.biomapa.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Etiqueta curta em fonte mono e caixa alta, com o ponto de lima à esquerda ("• CAMPUS UFRN · NATAL").
@Composable
fun Sobretitulo(
    texto: String,
    modifier: Modifier = Modifier,
    cor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondary),
        )
        TextoMono(texto = texto.uppercase(), cor = cor, tamanho = 12.sp, espacamento = 1.6.sp)
    }
}

@Composable
fun TextoMono(
    texto: String,
    modifier: Modifier = Modifier,
    cor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    tamanho: androidx.compose.ui.unit.TextUnit = 12.sp,
    espacamento: androidx.compose.ui.unit.TextUnit = 0.5.sp,
) {
    Text(
        text = texto,
        modifier = modifier,
        style =
            TextStyle(
                fontFamily = LocalMonoFontFamily.current,
                fontSize = tamanho,
                letterSpacing = espacamento,
                color = cor,
            ),
    )
}

// Ícone do app: quadrado arredondado em degradê com a folha e o ponto de lima.
@Composable
fun BioMapaLogo(
    modifier: Modifier = Modifier,
    tamanho: Dp = 96.dp,
) {
    val extras = LocalBioMapaColors.current
    Box(
        modifier =
            modifier
                .size(tamanho)
                .clip(RoundedCornerShape(tamanho * 0.28f))
                .background(Brush.linearGradient(listOf(extras.logoInicio, extras.logoFim))),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Default.Eco,
            contentDescription = null,
            tint = extras.logoConteudo,
            modifier = Modifier.size(tamanho * 0.42f),
        )
        Box(
            modifier =
                Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = -(tamanho * 0.14f), y = -(tamanho * 0.14f))
                    .size(tamanho * 0.16f)
                    .clip(CircleShape)
                    .background(extras.lima)
                    .border(tamanho * 0.025f, extras.logoConteudo, CircleShape),
        )
    }
}

// "BioMapa" com "Bio" na cor primária, como na marca.
@Composable
fun NomeDaMarca(
    modifier: Modifier = Modifier,
    estilo: TextStyle = MaterialTheme.typography.displaySmall,
) {
    Text(
        text =
            buildAnnotatedString {
                withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) { append("Bio") }
                withStyle(SpanStyle(color = MaterialTheme.colorScheme.onBackground)) { append("Mapa") }
            },
        modifier = modifier,
        style = estilo,
    )
}

private val AlturaBotao = 56.dp

@Composable
fun BotaoPrincipal(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(AlturaBotao),
        enabled = enabled,
        shape = MaterialTheme.shapes.large,
        colors =
            ButtonDefaults.buttonColors(
                disabledContainerColor = MaterialTheme.colorScheme.primaryContainer,
                disabledContentColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.55f),
            ),
        contentPadding = PaddingValues(horizontal = 20.dp),
        content = content,
    )
}

@Composable
fun BotaoSecundario(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(AlturaBotao),
        enabled = enabled,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
        colors =
            ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        contentPadding = PaddingValues(horizontal = 20.dp),
        content = content,
    )
}

// Conteúdo padrão dos botões: ícone opcional + texto.
@Composable
fun RowScope.ConteudoBotao(
    texto: String,
    icone: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
    if (icone != null) {
        Icon(icone, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(10.dp))
    }
    Text(texto, style = MaterialTheme.typography.titleMedium, maxLines = 1)
}

// Aviso de sucesso ou erro em faixa colorida, lido pelo leitor de tela assim que aparece.
@Composable
fun FaixaDeStatus(
    texto: String,
    erro: Boolean,
    modifier: Modifier = Modifier,
) {
    val fundo = if (erro) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
    val conteudo = if (erro) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .background(fundo)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = if (erro) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircle,
            contentDescription = null,
            tint = conteudo,
            modifier = Modifier.size(18.dp),
        )
        Text(text = texto, color = conteudo, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

// Chip de propriedade da planta ("Calmante", "Digestiva"...). O primeiro vem em destaque.
@Composable
fun ChipPropriedade(
    texto: String,
    destaque: Boolean,
    modifier: Modifier = Modifier,
) {
    val fundo = if (destaque) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer
    val cor = if (destaque) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(modifier = modifier, shape = CircleShape, color = fundo) {
        Text(
            text = texto,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (destaque) FontWeight.Bold else FontWeight.Medium,
            color = cor,
        )
    }
}

// Quadrado tingido com a folha, usado no lugar da foto e nos estados vazios.
@Composable
fun MiniaturaFolha(
    modifier: Modifier = Modifier,
    tamanho: Dp = 64.dp,
) {
    Box(
        modifier =
            modifier
                .size(tamanho)
                .clip(RoundedCornerShape(tamanho * 0.22f))
                .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Default.Eco,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(tamanho * 0.4f),
        )
    }
}

// Selo flutuante sobre o mapa ("OpenStreetMap · Você está aqui", "3 plantas mapeadas").
@Composable
fun SeloDoMapa(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            content = content,
        )
    }
}

@Composable
fun PontoVerde(modifier: Modifier = Modifier) {
    Box(
        modifier =
            modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
    )
}

@Composable
fun CartaoEstadoVazio(
    titulo: String,
    texto: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.extraLarge)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.extraLarge)
                .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        MiniaturaFolha(tamanho = 56.dp)
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Text(
            text = texto,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

// Indicador de carregamento com descrição para o leitor de tela (o texto visível não é lido duas vezes).
@Composable
fun IndicadorDeCarregamento(
    texto: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(32.dp).semantics { contentDescription = texto },
            strokeWidth = 3.dp,
        )
        Text(
            text = "$texto…",
            modifier = Modifier.clearAndSetSemantics {},
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

// Estado de erro: ícone conforme a falha, mensagem e o botão "Tentar de novo".
@Composable
fun CartaoDeErro(
    erro: ErroDaTela,
    onTentarDeNovo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val icone =
        when (erro.tipo) {
            TipoDeErro.SEM_CONEXAO -> Icons.Outlined.CloudOff
            TipoDeErro.RESPOSTA_INVALIDA -> Icons.Outlined.ErrorOutline
        }
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.extraLarge)
                .background(MaterialTheme.colorScheme.errorContainer)
                .padding(horizontal = 24.dp, vertical = 28.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(icone, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.size(36.dp))
        Text(
            text = erro.titulo,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onErrorContainer,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Text(
            text = erro.mensagem,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onErrorContainer,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(4.dp))
        BotaoPrincipal(onClick = onTentarDeNovo) {
            ConteudoBotao("Tentar de novo", Icons.Outlined.Refresh)
        }
    }
}
