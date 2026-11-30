package org.example.biomapa.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

// Motor HTTP de cada plataforma: OkHttp no Android, CIO no desktop, Darwin no iOS.
expect fun motorHttp(): HttpClientEngine

// ignoreUnknownKeys: uma coluna nova no backend não quebra o app.
val JsonDoBackend =
    Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

private const val TEMPO_LIMITE_MS = 15_000L

/**
 * Cliente do PostgREST do Supabase.
 * [tokenDaSessao] devolve o token de quem está logado; sem sessão, a chave pública (anon) vai no lugar.
 */
fun criarHttpClient(
    motor: HttpClientEngine,
    urlBase: String,
    chave: String,
    tokenDaSessao: () -> String? = { null },
): HttpClient =
    HttpClient(motor) {
        // Status 4xx e 5xx viram exceção (ResponseException), traduzida em FalhaDeDados.RespostaInvalida.
        expectSuccess = true
        install(ContentNegotiation) { json(JsonDoBackend) }
        install(HttpTimeout) {
            requestTimeoutMillis = TEMPO_LIMITE_MS
            connectTimeoutMillis = TEMPO_LIMITE_MS
        }
        defaultRequest {
            url(urlBase.trimEnd('/') + "/rest/v1/")
            headers.append("apikey", chave)
            headers.append(HttpHeaders.Authorization, "Bearer ${tokenDaSessao() ?: chave}")
        }
    }
