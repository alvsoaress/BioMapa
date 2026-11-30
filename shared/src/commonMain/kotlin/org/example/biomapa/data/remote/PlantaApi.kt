package org.example.biomapa.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

private const val TABELA = "plantas"
private const val COLUNAS = "id,user_id,nome,localizacao,latitude,longitude,propriedades_medicas,foto_url"

// Acesso à tabela "plantas" pela API REST do Supabase. Só fala em DTO; quem converte é o repositório.
class PlantaApi(
    private val http: HttpClient,
) {
    suspend fun listar(): List<PlantaDto> =
        traduzindoFalhas {
            http
                .get(TABELA) {
                    parameter("select", COLUNAS)
                    parameter("order", "id.asc")
                }.body()
        }

    suspend fun buscarPorId(id: Int): PlantaDto? =
        traduzindoFalhas {
            http
                .get(TABELA) {
                    parameter("select", COLUNAS)
                    parameter("id", "eq.$id")
                }.body<List<PlantaDto>>()
                .firstOrNull()
        }

    suspend fun cadastrar(planta: PlantaDto) {
        traduzindoFalhas {
            http.post(TABELA) {
                contentType(ContentType.Application.Json)
                header("Prefer", "return=minimal")
                setBody(planta)
            }
        }
    }
}
