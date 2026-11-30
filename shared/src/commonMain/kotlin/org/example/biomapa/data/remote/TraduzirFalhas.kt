package org.example.biomapa.data.remote

import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.plugins.ResponseException
import io.ktor.serialization.ContentConvertException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import org.example.biomapa.domain.falha.FalhaDeDados

/**
 * Executa uma chamada ao backend e troca as exceções da biblioteca por falhas do domínio:
 * - o servidor respondeu com erro ou com JSON fora do formato -> RespostaInvalida
 * - qualquer outra falha antes de haver resposta (rede, DNS, tempo esgotado) -> SemConexao
 */
@Suppress("TooGenericExceptionCaught")
internal suspend fun <T> traduzindoFalhas(chamada: suspend () -> T): T =
    try {
        chamada()
    } catch (e: CancellationException) {
        throw e
    } catch (e: FalhaDeDados) {
        throw e
    } catch (e: ResponseException) {
        throw FalhaDeDados.RespostaInvalida(e)
    } catch (e: ContentConvertException) {
        throw FalhaDeDados.RespostaInvalida(e)
    } catch (e: NoTransformationFoundException) {
        throw FalhaDeDados.RespostaInvalida(e)
    } catch (e: SerializationException) {
        throw FalhaDeDados.RespostaInvalida(e)
    } catch (e: Exception) {
        throw FalhaDeDados.SemConexao(e)
    }
