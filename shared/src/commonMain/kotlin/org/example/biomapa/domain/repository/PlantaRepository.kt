package org.example.biomapa.domain.repository

import org.example.biomapa.domain.model.ListaDePlantas
import org.example.biomapa.domain.model.Planta

// Todas as funções lançam apenas FalhaDeDados (SemConexao ou RespostaInvalida).
interface PlantaRepository {
    suspend fun listar(): ListaDePlantas

    suspend fun buscarPorId(id: Int): Planta?

    suspend fun cadastrar(planta: Planta)
}
