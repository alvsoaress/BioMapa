package org.example.biomapa.data

import org.example.biomapa.data.local.CacheDePlantas
import org.example.biomapa.data.remote.PlantaApi
import org.example.biomapa.data.remote.paraDominio
import org.example.biomapa.data.remote.paraDto
import org.example.biomapa.domain.falha.FalhaDeDados
import org.example.biomapa.domain.model.ListaDePlantas
import org.example.biomapa.domain.model.Planta
import org.example.biomapa.domain.repository.PlantaRepository

// O backend é a fonte da verdade; a cópia local só entra quando ele não pode ser alcançado.
class PlantaRepositoryImpl(
    private val api: PlantaApi,
    private val cache: CacheDePlantas,
) : PlantaRepository {
    override suspend fun listar(): ListaDePlantas =
        try {
            val recebidas = api.listar()
            cache.salvar(recebidas)
            ListaDePlantas(plantas = recebidas.map { it.paraDominio() }, desatualizada = false)
        } catch (semConexao: FalhaDeDados.SemConexao) {
            val guardadas = cache.ler() ?: throw semConexao
            ListaDePlantas(plantas = guardadas.map { it.paraDominio() }, desatualizada = true)
        }

    override suspend fun buscarPorId(id: Int): Planta? =
        try {
            api.buscarPorId(id)?.paraDominio()
        } catch (semConexao: FalhaDeDados.SemConexao) {
            val guardadas = cache.ler() ?: throw semConexao
            guardadas.firstOrNull { it.id == id }?.paraDominio() ?: throw semConexao
        }

    override suspend fun cadastrar(planta: Planta) {
        api.cadastrar(planta.paraDto())
    }
}
