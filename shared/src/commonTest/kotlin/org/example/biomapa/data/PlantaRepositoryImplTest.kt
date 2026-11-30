package org.example.biomapa.data

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.utils.io.errors.IOException
import kotlinx.coroutines.test.runTest
import org.example.biomapa.data.local.CacheDePlantas
import org.example.biomapa.data.remote.PlantaApi
import org.example.biomapa.data.remote.PlantaDto
import org.example.biomapa.data.remote.criarHttpClient
import org.example.biomapa.domain.falha.FalhaDeDados
import org.example.biomapa.domain.model.ListaDePlantas
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class CacheEmMemoria(
    var guardadas: List<PlantaDto>? = null,
) : CacheDePlantas {
    override suspend fun salvar(plantas: List<PlantaDto>) {
        guardadas = plantas
    }

    override suspend fun ler() = guardadas
}

private const val JSON_DO_BACKEND =
    """[{"id":1,"user_id":"u1","nome":"Boldo","localizacao":"Setor II","latitude":-5.84,"longitude":-35.19,
    "propriedades_medicas":"Digestiva","foto_url":null,"coluna_nova":"ignorada"}]"""

private val cabecalhoJson = headersOf(HttpHeaders.ContentType, "application/json")

class PlantaRepositoryImplTest {
    private val cache = CacheEmMemoria()

    private fun repositorio(motor: MockEngine) =
        PlantaRepositoryImpl(
            api = PlantaApi(criarHttpClient(motor, urlBase = "https://teste.supabase.co", chave = "chave")),
            cache = cache,
        )

    @Test
    fun respostaDoBackendViraEntidadeEFicaGuardada() =
        runTest {
            val motor =
                MockEngine { requisicao ->
                    assertEquals("/rest/v1/plantas", requisicao.url.encodedPath)
                    assertEquals("chave", requisicao.headers["apikey"])
                    respond(JSON_DO_BACKEND, HttpStatusCode.OK, cabecalhoJson)
                }

            val resultado = repositorio(motor).listar()

            assertEquals("Boldo", resultado.plantas.single().nome)
            assertEquals("Digestiva", resultado.plantas.single().propriedadesMedicas)
            assertEquals(false, resultado.desatualizada)
            assertEquals(1, cache.guardadas?.size)
        }

    @Test
    fun status500ViraRespostaInvalida() =
        runTest {
            val motor = MockEngine { respondError(HttpStatusCode.InternalServerError) }
            assertFailsWith<FalhaDeDados.RespostaInvalida> { repositorio(motor).listar() }
        }

    @Test
    fun jsonForaDoFormatoViraRespostaInvalida() =
        runTest {
            val motor = MockEngine { respond("""{"mensagem":"não é uma lista"}""", HttpStatusCode.OK, cabecalhoJson) }
            assertFailsWith<FalhaDeDados.RespostaInvalida> { repositorio(motor).listar() }
        }

    @Test
    fun semConexaoESemCopiaLocalViraSemConexao() =
        runTest {
            val motor = MockEngine { throw IOException("rede fora do ar") }
            assertFailsWith<FalhaDeDados.SemConexao> { repositorio(motor).listar() }
        }

    @Test
    fun semConexaoDevolveACopiaLocalMarcadaComoDesatualizada() =
        runTest {
            cache.guardadas = listOf(PlantaDto(id = 7, userId = "u1", nome = "Aroeira", localizacao = "RU", propriedadesMedicas = "Cicatrizante"))
            val motor = MockEngine { throw IOException("rede fora do ar") }

            val resultado: ListaDePlantas = repositorio(motor).listar()

            assertTrue(resultado.desatualizada)
            assertEquals("Aroeira", resultado.plantas.single().nome)
        }

    @Test
    fun buscarIdInexistenteDevolveNull() =
        runTest {
            val motor =
                MockEngine { requisicao ->
                    assertEquals("eq.42", requisicao.url.parameters["id"])
                    respond("[]", HttpStatusCode.OK, cabecalhoJson)
                }
            assertNull(repositorio(motor).buscarPorId(42))
        }
}
