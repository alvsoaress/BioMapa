package org.example.biomapa.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.example.biomapa.domain.falha.FalhaDeDados
import org.example.biomapa.domain.repository.AuthRepository
import org.example.biomapa.domain.validacao.isEmailValid
import org.example.biomapa.domain.validacao.isPasswordValid

data class AuthEstado(
    val modoLogin: Boolean = true,
    val nome: String = "",
    val sobrenome: String = "",
    val email: String = "",
    val senha: String = "",
    val carregando: Boolean = false,
    val erro: String? = null,
    val autenticado: Boolean = false,
) {
    val emailComErro: Boolean get() = email.isNotBlank() && !isEmailValid(email)
    val senhaComErro: Boolean get() = senha.isNotBlank() && !isPasswordValid(senha)

    val formularioValido: Boolean
        get() =
            isEmailValid(email) &&
                isPasswordValid(senha) &&
                (modoLogin || (nome.isNotBlank() && sobrenome.isNotBlank()))
}

class AuthViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {
    private val _estado = MutableStateFlow(AuthEstado())
    val estado: StateFlow<AuthEstado> = _estado.asStateFlow()

    fun alterarNome(valor: String) = _estado.update { it.copy(nome = valor) }

    fun alterarSobrenome(valor: String) = _estado.update { it.copy(sobrenome = valor) }

    fun alterarEmail(valor: String) = _estado.update { it.copy(email = valor) }

    fun alterarSenha(valor: String) = _estado.update { it.copy(senha = valor) }

    fun alternarModo() = _estado.update { it.copy(modoLogin = !it.modoLogin, erro = null) }

    fun enviar() {
        val atual = _estado.value
        if (!atual.formularioValido || atual.carregando) return

        _estado.update { it.copy(carregando = true, erro = null) }
        viewModelScope.launch {
            try {
                if (atual.modoLogin) {
                    authRepository.entrar(atual.email.trim(), atual.senha)
                } else {
                    authRepository.criarConta(atual.nome.trim(), atual.sobrenome.trim(), atual.email.trim(), atual.senha)
                }
                _estado.update { it.copy(carregando = false, autenticado = true) }
            } catch (falha: FalhaDeDados) {
                _estado.update { it.copy(carregando = false, erro = mensagemDeAutenticacao(falha, atual.modoLogin)) }
            }
        }
    }
}

private fun mensagemDeAutenticacao(
    falha: FalhaDeDados,
    modoLogin: Boolean,
): String =
    when (falha) {
        is FalhaDeDados.SemConexao -> "Sem conexão com o servidor. Confira sua internet e tente de novo."
        is FalhaDeDados.AutenticacaoRecusada ->
            if (modoLogin) "E-mail ou senha incorretos." else "Não foi possível criar a conta com esses dados."
        is FalhaDeDados.RespostaInvalida -> "O servidor respondeu com erro. Tente de novo em instantes."
    }
