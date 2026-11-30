@file:Suppress("SpellCheckingInspection")

package org.example.biomapa.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CreatePlantScreen(
    onPlantCreated: () -> Unit,
    onBack: () -> Unit,
    actions: @Composable () -> Unit = {},
    viewModel: CadastroViewModel = koinViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    LaunchedEffect(estado.salva) {
        if (estado.salva) onPlantCreated()
    }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = LarguraMaximaConteudo).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            CabecalhoNovaDescoberta(actions = actions)

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    BioMapaTextField(
                        value = estado.nome,
                        onValueChange = viewModel::alterarNome,
                        label = "Nome da Planta (Popular ou Científico)",
                        placeholder = "Ex: Boldo, Erva-cidreira…",
                        isError = estado.erroNome != null,
                        supportingText = estado.erroNome,
                    )

                    BioMapaTextField(
                        value = estado.localizacao,
                        onValueChange = viewModel::alterarLocalizacao,
                        label = "Referência da localização (Ex: Perto da Biblioteca)",
                        placeholder = "Ex: Perto da Biblioteca",
                        leadingIcon = { Icon(Icons.Outlined.Place, contentDescription = null) },
                        singleLine = false,
                        maxLines = 3,
                        isError = estado.erroLocalizacao != null,
                        supportingText = estado.erroLocalizacao,
                    )

                    Column {
                        val erroCoordenadas = estado.erroCoordenadas
                        RotuloDeCampo(texto = "Localização no mapa", erro = erroCoordenadas != null)
                        LocationPickerCard(
                            selectedLatitude = estado.latitude,
                            selectedLongitude = estado.longitude,
                            onLocationSelected = viewModel::escolherPosicao,
                            modifier = Modifier.fillMaxWidth().height(260.dp),
                            erro = erroCoordenadas != null,
                        )
                        if (erroCoordenadas != null) {
                            Text(
                                text = erroCoordenadas,
                                modifier = Modifier.padding(start = 4.dp, top = 6.dp),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }

                    BioMapaTextField(
                        value = estado.propriedades,
                        onValueChange = viewModel::alterarPropriedades,
                        label = "Propriedades Médicas e Usos",
                        placeholder = "Ex: auxilia na digestão, calmante leve, anti-inflamatória…",
                        leadingIcon = { Icon(Icons.Outlined.Info, contentDescription = null) },
                        singleLine = false,
                        minLines = 4,
                        maxLines = 6,
                        isError = estado.erroPropriedades != null,
                        supportingText = estado.erroPropriedades,
                    )
                }
            }

            estado.aviso?.let { texto -> FaixaDeStatus(texto = texto, erro = true) }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                BotaoSecundario(
                    onClick = onBack,
                    enabled = !estado.salvando,
                    modifier = Modifier.weight(1f),
                ) {
                    ConteudoBotao("Cancelar")
                }

                BotaoPrincipal(
                    onClick = viewModel::salvar,
                    modifier = Modifier.weight(1f),
                    enabled = estado.podeSalvar,
                ) {
                    if (estado.salvando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    } else {
                        ConteudoBotao("Salvar", Icons.Outlined.Check)
                    }
                }
            }
        }
    }
}

@Composable
private fun CabecalhoNovaDescoberta(actions: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Sobretitulo(texto = "Registro de campo")
                Text(
                    text = "Nova Descoberta 🌿",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() },
                )
            }
            actions()
        }
        Text(
            text = "Preencha os dados da planta que você encontrou.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview
@Composable
fun CreatePlantScreenPreview() {
    BioMapaTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            CreatePlantScreen(
                viewModel = remember { CadastroViewModel(PlantaRepositoryPreview, AuthRepositoryPreview) },
                onPlantCreated = {},
                onBack = {},
            )
        }
    }
}
