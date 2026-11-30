package org.example.biomapa.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.example.biomapa.domain.falha.FalhaDeDados
import org.example.biomapa.domain.model.Planta
import org.example.biomapa.domain.repository.AuthRepository
import org.example.biomapa.domain.repository.PlantaRepository
import org.example.biomapa.domain.validacao.ErrosPlanta
import org.example.biomapa.domain.validacao.validarPlanta

data class CadastroEstado(
    val nome: String = "",
    val localizacao: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val propriedades: String = "",
    // O erro de um campo só aparece depois que a pessoa mexe nele.
    val nomeTocado: Boolean = false,
    val localizacaoTocada: Boolean = false,
    val propriedadesTocadas: Boolean = false,
    val salvando: Boolean = false,
    // Aviso de falha ao salvar; os campos continuam preenchidos.
    val aviso: String? = null,
    val salva: Boolean = false,
) {
    val erros: ErrosPlanta
        get() = validarPlanta(nome, localizacao, latitude, longitude, propriedades)

    private val algumCampoTocado: Boolean
        get() = nomeTocado || localizacaoTocada || propriedadesTocadas

    val erroNome: String? get() = erros.nome.takeIf { nomeTocado }
    val erroLocalizacao: String? get() = erros.localizacao.takeIf { localizacaoTocada }
    val erroCoordenadas: String? get() = erros.coordenadas.takeIf { algumCampoTocado }
    val erroPropriedades: String? get() = erros.propriedades.takeIf { propriedadesTocadas }

    val podeSalvar: Boolean get() = !salvando && erros.valido
}

class CadastroViewModel(
    private val plantaRepository: PlantaRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {
    private val _estado = MutableStateFlow(CadastroEstado())
    val estado: StateFlow<CadastroEstado> = _estado.asStateFlow()

    fun alterarNome(valor: String) = _estado.update { it.copy(nome = valor, nomeTocado = true) }

    fun alterarLocalizacao(valor: String) = _estado.update { it.copy(localizacao = valor, localizacaoTocada = true) }

    fun alterarPropriedades(valor: String) = _estado.update { it.copy(propriedades = valor, propriedadesTocadas = true) }

    fun escolherPosicao(
        latitude: Double,
        longitude: Double,
    ) = _estado.update { it.copy(latitude = latitude, longitude = longitude) }

    fun salvar() {
        val atual = _estado.value
        if (!atual.erros.valido) {
            _estado.update { it.copy(nomeTocado = true, localizacaoTocada = true, propriedadesTocadas = true) }
            return
        }
        if (atual.salvando) return

        val usuarioId = authRepository.usuarioAtualId()
        if (usuarioId == null) {
            _estado.update { it.copy(aviso = "Entre na sua conta para registrar uma planta.") }
            return
        }

        _estado.update { it.copy(salvando = true, aviso = null) }
        viewModelScope.launch {
            try {
                plantaRepository.cadastrar(
                    Planta(
                        userId = usuarioId,
                        nome = atual.nome.trim(),
                        localizacao = atual.localizacao.trim(),
                        latitude = atual.latitude,
                        longitude = atual.longitude,
                        propriedadesMedicas = atual.propriedades.trim(),
                    ),
                )
                _estado.update { it.copy(salvando = false, salva = true) }
            } catch (falha: FalhaDeDados) {
                _estado.update { it.copy(salvando = false, aviso = mensagemAoSalvar(falha)) }
            }
        }
    }
}

private fun mensagemAoSalvar(falha: FalhaDeDados): String =
    when (falha) {
        is FalhaDeDados.SemConexao -> "Sem conexão: a planta não foi salva. Seus dados continuam aqui; tente de novo."
        is FalhaDeDados.RespostaInvalida, is FalhaDeDados.AutenticacaoRecusada ->
            "O servidor recusou o registro. Seus dados continuam aqui; tente de novo em instantes."
    }
