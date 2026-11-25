@file:Suppress("SpellCheckingInspection")

package org.example.biomapa.presentation

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.example.biomapa.domain.repository.AuthRepository
import org.example.biomapa.domain.validacao.isEmailValid
import org.example.biomapa.domain.validacao.isPasswordValid
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun AuthScreen(
    authRepository: AuthRepository,
    onAuthSuccess: () -> Unit,
    actions: @Composable () -> Unit = {},
) {
    var emailText by remember { mutableStateOf("") }
    var passwordText by remember { mutableStateOf("") }
    var isLoginMode by remember { mutableStateOf(true) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var nomeText by remember { mutableStateOf("") }
    var sobrenomeText by remember { mutableStateOf("") }

    val coroutineScope = rememberCoroutineScope()

    val emailError = emailText.isNotBlank() && !isEmailValid(emailText)
    val passwordError = passwordText.isNotBlank() && !isPasswordValid(passwordText)

    val isFormValid =
        if (isLoginMode) {
            isEmailValid(emailText) && isPasswordValid(passwordText)
        } else {
            nomeText.isNotBlank() && sobrenomeText.isNotBlank() && isEmailValid(emailText) && isPasswordValid(passwordText)
        }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            actions()
        }
        Spacer(modifier = Modifier.height(24.dp))
        BioMapaLogo(tamanho = 88.dp)
        Spacer(modifier = Modifier.height(20.dp))
        NomeDaMarca(modifier = Modifier.semantics { heading() })
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (isLoginMode) "Que bom ter você de volta!" else "Junte-se à nossa comunidade",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(28.dp))

        Card(
            modifier =
                Modifier
                    .widthIn(max = LarguraMaximaConteudo)
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.extraLarge),
            shape = MaterialTheme.shapes.extraLarge,
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Sobretitulo(texto = if (isLoginMode) "Acesso" else "Nova conta")

                if (!isLoginMode) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        BioMapaTextField(
                            value = nomeText,
                            onValueChange = { nomeText = it },
                            label = "Nome",
                            placeholder = "Ana",
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        )
                        BioMapaTextField(
                            value = sobrenomeText,
                            onValueChange = { sobrenomeText = it },
                            label = "Sobrenome",
                            placeholder = "Souza",
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        )
                    }
                }

                BioMapaTextField(
                    value = emailText,
                    onValueChange = { emailText = it },
                    label = "E-mail acadêmico ou pessoal",
                    placeholder = "seu.nome@ufrn.br",
                    leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    isError = emailError,
                    supportingText = if (emailError) "Insira um e-mail válido (ex: teste@email.com)" else null,
                )

                CampoSenha(
                    value = passwordText,
                    onValueChange = { passwordText = it },
                    isError = passwordError,
                )

                errorMessage?.let { FaixaDeStatus(texto = it, erro = true) }

                BotaoPrincipal(
                    onClick = {
                        coroutineScope.launch {
                            isLoading = true
                            errorMessage = null
                            try {
                                if (isLoginMode) {
                                    authRepository.entrar(emailText, passwordText)
                                } else {
                                    authRepository.criarConta(nomeText, sobrenomeText, emailText, passwordText)
                                }
                                onAuthSuccess()
                            } catch (e: Exception) {
                                errorMessage = "Falha: ${e.message}"
                            } finally {
                                isLoading = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading && isFormValid,
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    } else {
                        ConteudoBotao(
                            texto = if (isLoginMode) "Entrar no BioMapa" else "Cadastrar",
                            icone = if (isLoginMode) Icons.AutoMirrored.Filled.ArrowForward else null,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = {
            isLoginMode = !isLoginMode
            errorMessage = null
        }) {
            Text(
                text =
                    buildAnnotatedString {
                        append(if (isLoginMode) "Ainda não tem conta?  " else "Já faz parte?  ")
                        withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)) {
                            append(if (isLoginMode) "Crie uma agora" else "Faça login")
                        }
                    },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        TextoMono(
            texto = "UFRN · NATAL, RN — FEITO POR EXPLORADORES",
            cor = MaterialTheme.colorScheme.outline,
            tamanho = MaterialTheme.typography.labelSmall.fontSize,
            espacamento = MaterialTheme.typography.labelSmall.letterSpacing,
        )
    }
}

@Composable
private fun CampoSenha(
    value: String,
    onValueChange: (String) -> Unit,
    isError: Boolean,
) {
    var senhaVisivel by remember { mutableStateOf(false) }
    BioMapaTextField(
        value = value,
        onValueChange = onValueChange,
        label = "Senha (mínimo 6 caracteres)",
        placeholder = "••••••",
        leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
        trailingIcon = {
            IconButton(onClick = { senhaVisivel = !senhaVisivel }) {
                Icon(
                    imageVector = if (senhaVisivel) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    contentDescription = if (senhaVisivel) "Ocultar senha" else "Mostrar senha",
                )
            }
        },
        visualTransformation = if (senhaVisivel) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        isError = isError,
        supportingText = if (isError) "A senha deve ter pelo menos 6 caracteres" else null,
    )
}

@Preview
@Composable
fun AuthScreenPreview() {
    BioMapaTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            AuthScreen(authRepository = AuthRepositoryPreview, onAuthSuccess = {})
        }
    }
}
