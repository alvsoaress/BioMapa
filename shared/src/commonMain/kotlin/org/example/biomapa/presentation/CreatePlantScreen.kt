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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.example.biomapa.domain.model.Planta
import org.example.biomapa.domain.repository.AuthRepository
import org.example.biomapa.domain.repository.PlantaRepository
import org.example.biomapa.domain.validacao.validarPlanta
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun CreatePlantScreen(
    plantaRepository: PlantaRepository,
    authRepository: AuthRepository,
    onPlantCreated: () -> Unit,
    onBack: () -> Unit,
    actions: @Composable () -> Unit = {},
) {
    var nome by remember { mutableStateOf("") }
    var localizacao by remember { mutableStateOf("") }
    var selectedLatitude by remember { mutableStateOf<Double?>(null) }
    var selectedLongitude by remember { mutableStateOf<Double?>(null) }
    var propriedades by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    // O erro de um campo só aparece depois que a pessoa mexe nele; o Salvar fica desabilitado desde o início.
    var nomeTocado by remember { mutableStateOf(false) }
    var localizacaoTocada by remember { mutableStateOf(false) }
    var propriedadesTocadas by remember { mutableStateOf(false) }
    val algumCampoTocado = nomeTocado || localizacaoTocada || propriedadesTocadas

    val coroutineScope = rememberCoroutineScope()
    val erros = validarPlanta(nome, localizacao, selectedLatitude, selectedLongitude, propriedades)
    val erroNome = erros.nome.takeIf { nomeTocado }
    val erroLocalizacao = erros.localizacao.takeIf { localizacaoTocada }
    val erroCoordenadas = erros.coordenadas.takeIf { algumCampoTocado }
    val erroPropriedades = erros.propriedades.takeIf { propriedadesTocadas }

    val salvar: () -> Unit = {
        coroutineScope.launch {
            isLoading = true
            message = null
            try {
                val currentUserId = authRepository.usuarioAtualId()
                if (currentUserId == null) {
                    message = "Erro: Usuário não autenticado."
                    return@launch
                }

                val novaPlanta =
                    Planta(
                        userId = currentUserId,
                        nome = nome,
                        localizacao = localizacao,
                        latitude = selectedLatitude,
                        longitude = selectedLongitude,
                        propriedadesMedicas = propriedades,
                    )

                plantaRepository.cadastrar(novaPlanta)
                message = "Planta cadastrada com sucesso!"
                onPlantCreated()
            } catch (e: Exception) {
                // e.message inclui a URL e os headers da requisição, com o token de acesso.
                message = "Erro: não foi possível salvar a planta. Verifique sua conexão e tente novamente."
            } finally {
                isLoading = false
            }
        }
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
                        value = nome,
                        onValueChange = {
                            nome = it
                            nomeTocado = true
                        },
                        label = "Nome da Planta (Popular ou Científico)",
                        placeholder = "Ex: Boldo, Erva-cidreira…",
                        isError = erroNome != null,
                        supportingText = erroNome,
                    )

                    BioMapaTextField(
                        value = localizacao,
                        onValueChange = {
                            localizacao = it
                            localizacaoTocada = true
                        },
                        label = "Referência da localização (Ex: Perto da Biblioteca)",
                        placeholder = "Ex: Perto da Biblioteca",
                        leadingIcon = { Icon(Icons.Outlined.Place, contentDescription = null) },
                        singleLine = false,
                        maxLines = 3,
                        isError = erroLocalizacao != null,
                        supportingText = erroLocalizacao,
                    )

                    Column {
                        RotuloDeCampo(texto = "Localização no mapa", erro = erroCoordenadas != null)
                        LocationPickerCard(
                            selectedLatitude = selectedLatitude,
                            selectedLongitude = selectedLongitude,
                            onLocationSelected = { latitude, longitude ->
                                selectedLatitude = latitude
                                selectedLongitude = longitude
                            },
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
                        value = propriedades,
                        onValueChange = {
                            propriedades = it
                            propriedadesTocadas = true
                        },
                        label = "Propriedades Médicas e Usos",
                        placeholder = "Ex: auxilia na digestão, calmante leve, anti-inflamatória…",
                        leadingIcon = { Icon(Icons.Outlined.Info, contentDescription = null) },
                        singleLine = false,
                        minLines = 4,
                        maxLines = 6,
                        isError = erroPropriedades != null,
                        supportingText = erroPropriedades,
                    )
                }
            }

            message?.let { texto ->
                FaixaDeStatus(texto = texto.removePrefix("Erro: "), erro = texto.startsWith("Erro"))
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                BotaoSecundario(
                    onClick = onBack,
                    enabled = !isLoading,
                    modifier = Modifier.weight(1f),
                ) {
                    ConteudoBotao("Cancelar")
                }

                BotaoPrincipal(
                    onClick = salvar,
                    modifier = Modifier.weight(1f),
                    enabled = !isLoading && erros.valido,
                ) {
                    if (isLoading) {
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
                plantaRepository = PlantaRepositoryPreview,
                authRepository = AuthRepositoryPreview,
                onPlantCreated = {},
                onBack = {},
            )
        }
    }
}
