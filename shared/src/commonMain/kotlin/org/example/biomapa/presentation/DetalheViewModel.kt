package org.example.biomapa.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.example.biomapa.domain.falha.FalhaDeDados
import org.example.biomapa.domain.model.Planta
import org.example.biomapa.domain.repository.PlantaRepository

sealed interface EstadoDoDetalhe {
    data object Carregando : EstadoDoDetalhe

    // O "vazio" do detalhe: o id não existe (link antigo ou registro removido).
    data object NaoEncontrada : EstadoDoDetalhe

    data class Sucesso(
        val planta: Planta,
    ) : EstadoDoDetalhe

    data class Erro(
        val erro: ErroDaTela,
    ) : EstadoDoDetalhe
}

class DetalheViewModel(
    private val plantaId: Int,
    private val plantaRepository: PlantaRepository,
) : ViewModel() {
    private val _estado = MutableStateFlow<EstadoDoDetalhe>(EstadoDoDetalhe.Carregando)
    val estado: StateFlow<EstadoDoDetalhe> = _estado.asStateFlow()

    init {
        carregar()
    }

    fun tentarDeNovo() = carregar()

    private fun carregar() {
        _estado.value = EstadoDoDetalhe.Carregando
        viewModelScope.launch {
            _estado.value =
                try {
                    plantaRepository.buscarPorId(plantaId)?.let { EstadoDoDetalhe.Sucesso(it) }
                        ?: EstadoDoDetalhe.NaoEncontrada
                } catch (falha: FalhaDeDados) {
                    EstadoDoDetalhe.Erro(falha.paraErroDaTela())
                }
        }
    }
}
