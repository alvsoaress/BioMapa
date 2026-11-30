package org.example.biomapa.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.example.biomapa.domain.falha.FalhaDeDados
import org.example.biomapa.domain.model.Planta
import org.example.biomapa.domain.repository.AuthRepository
import org.example.biomapa.domain.repository.PlantaRepository

// Os quatro estados da lista. A tela trata cada um num when sem else.
sealed interface EstadoDaLista {
    data object Carregando : EstadoDaLista

    data object Vazio : EstadoDaLista

    data class Sucesso(
        val plantas: List<Planta>,
        // true quando a lista veio da cópia local porque o backend não respondeu.
        val desatualizada: Boolean = false,
    ) : EstadoDaLista

    data class Erro(
        val erro: ErroDaTela,
    ) : EstadoDaLista
}

data class HomeEstado(
    val lista: EstadoDaLista = EstadoDaLista.Carregando,
    val busca: String = "",
) {
    val plantasVisiveis: List<Planta>
        get() = (lista as? EstadoDaLista.Sucesso)?.plantas?.let { filtrarPlantas(it, busca) }.orEmpty()
}

class HomeViewModel(
    private val plantaRepository: PlantaRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {
    private val _estado = MutableStateFlow(HomeEstado())
    val estado: StateFlow<HomeEstado> = _estado.asStateFlow()

    private var carga: Job? = null

    // Chamado sempre que a Home aparece, para incluir uma planta recém-cadastrada.
    // Se já há uma lista na tela, ela continua visível enquanto a nova chega.
    fun carregar() {
        carga?.cancel()
        val listaAtual = _estado.value.lista
        if (listaAtual !is EstadoDaLista.Sucesso) {
            _estado.update { it.copy(lista = EstadoDaLista.Carregando) }
        }
        carga =
            viewModelScope.launch {
                val nova =
                    try {
                        val resultado = plantaRepository.listar()
                        if (resultado.plantas.isEmpty()) {
                            EstadoDaLista.Vazio
                        } else {
                            EstadoDaLista.Sucesso(resultado.plantas, resultado.desatualizada)
                        }
                    } catch (falha: FalhaDeDados) {
                        // Numa atualização que falhou, a lista que já estava na tela fica.
                        listaAtual as? EstadoDaLista.Sucesso ?: EstadoDaLista.Erro(falha.paraErroDaTela())
                    }
                _estado.update { it.copy(lista = nova) }
            }
    }

    fun tentarDeNovo() = carregar()

    fun alterarBusca(busca: String) {
        _estado.update { it.copy(busca = busca) }
    }

    fun sair(aoSair: () -> Unit) {
        viewModelScope.launch {
            authRepository.sair()
            aoSair()
        }
    }
}
