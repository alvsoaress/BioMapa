package org.example.biomapa.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.example.biomapa.domain.repository.AuthRepository

// Primeira tela do app: decide entre login e Home depois de restaurar a sessão salva.
sealed interface EstadoDaSessao {
    data object Verificando : EstadoDaSessao

    data object Logado : EstadoDaSessao

    data object Deslogado : EstadoDaSessao
}

class SessaoViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {
    private val _estado = MutableStateFlow<EstadoDaSessao>(EstadoDaSessao.Verificando)
    val estado: StateFlow<EstadoDaSessao> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            _estado.value = if (authRepository.estaLogado()) EstadoDaSessao.Logado else EstadoDaSessao.Deslogado
        }
    }
}
