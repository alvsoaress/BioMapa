package org.example.biomapa.dubles

import kotlinx.coroutines.delay
import org.example.biomapa.domain.falha.FalhaDeDados
import org.example.biomapa.domain.model.ListaDePlantas
import org.example.biomapa.domain.model.Planta
import org.example.biomapa.domain.repository.AuthRepository
import org.example.biomapa.domain.repository.PlantaRepository

val BOLDO =
    Planta(
        id = 1,
        userId = "u1",
        nome = "Boldo",
        localizacao = "Setor de Aulas II",
        latitude = -5.84,
        longitude = -35.19,
        propriedadesMedicas = "Auxilia na digestão.",
    )

val CIDREIRA =
    Planta(
        id = 2,
        userId = "u1",
        nome = "Erva-cidreira",
        localizacao = "Biblioteca Central",
        latitude = -5.83,
        longitude = -35.20,
        propriedadesMedicas = "Calmante leve.",
    )

// Dublê do repositório: resposta configurável e demora em tempo virtual (0 = responde na hora).
class PlantaRepositoryFalso(
    var demoraMs: Long = 1_000,
    var respostaDaLista: () -> ListaDePlantas = { ListaDePlantas(listOf(BOLDO, CIDREIRA)) },
    var falhaAoCadastrar: FalhaDeDados? = null,
) : PlantaRepository {
    val cadastradas = mutableListOf<Planta>()
    var chamadasDeListar = 0
        private set

    override suspend fun listar(): ListaDePlantas {
        chamadasDeListar++
        esperar()
        return respostaDaLista()
    }

    override suspend fun buscarPorId(id: Int): Planta? {
        esperar()
        return respostaDaLista().plantas.firstOrNull { it.id == id }
    }

    override suspend fun cadastrar(planta: Planta) {
        esperar()
        falhaAoCadastrar?.let { throw it }
        cadastradas += planta
    }

    private suspend fun esperar() {
        if (demoraMs > 0) delay(demoraMs)
    }
}

class AuthRepositoryFalso(
    var logado: Boolean = true,
    var falhaAoEntrar: FalhaDeDados? = null,
) : AuthRepository {
    var saiu = false
        private set

    override suspend fun estaLogado() = logado

    override fun usuarioAtualId(): String? = "u1".takeIf { logado }

    override suspend fun entrar(
        email: String,
        senha: String,
    ) {
        falhaAoEntrar?.let { throw it }
        logado = true
    }

    override suspend fun criarConta(
        nome: String,
        sobrenome: String,
        email: String,
        senha: String,
    ) = entrar(email, senha)

    override suspend fun sair() {
        saiu = true
        logado = false
    }
}
