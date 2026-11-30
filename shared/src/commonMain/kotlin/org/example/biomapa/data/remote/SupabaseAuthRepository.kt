package org.example.biomapa.data.remote

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.gotrue.SessionStatus
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.example.biomapa.domain.falha.FalhaDeDados
import org.example.biomapa.domain.repository.AuthRepository

class SupabaseAuthRepository(
    private val client: SupabaseClient,
) : AuthRepository {
    // A sessão salva é restaurada do armazenamento de forma assíncrona; esperamos por ela antes de responder.
    // Sem rede, uma sessão salva com token vencido fica em NetworkError: a pessoa continua logada e o app
    // abre com a cópia local.
    override suspend fun estaLogado(): Boolean {
        client.auth.awaitInitialization()
        return client.auth.currentSessionOrNull() != null ||
            client.auth.sessionStatus.value is SessionStatus.NetworkError
    }

    override fun usuarioAtualId(): String? = client.auth.currentUserOrNull()?.id

    override suspend fun entrar(
        email: String,
        senha: String,
    ) {
        traduzindoFalhasDaAuth {
            client.auth.signInWith(Email) {
                this.email = email
                password = senha
            }
        }
    }

    override suspend fun criarConta(
        nome: String,
        sobrenome: String,
        email: String,
        senha: String,
    ) {
        traduzindoFalhasDaAuth {
            client.auth.signUpWith(Email) {
                this.email = email
                password = senha
                data =
                    buildJsonObject {
                        put("nome", nome)
                        put("sobrenome", sobrenome)
                    }
            }
        }
    }

    // Sair funciona mesmo sem rede: se o servidor não for avisado, a sessão local é apagada assim mesmo.
    @Suppress("TooGenericExceptionCaught")
    override suspend fun sair() {
        try {
            client.auth.signOut()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            client.auth.clearSession()
        }
    }
}

// O Supabase lança RestException quando responde recusando; o resto é falha de rede.
@Suppress("TooGenericExceptionCaught")
private suspend fun traduzindoFalhasDaAuth(chamada: suspend () -> Unit) {
    try {
        chamada()
    } catch (e: CancellationException) {
        throw e
    } catch (e: RestException) {
        throw FalhaDeDados.AutenticacaoRecusada(e)
    } catch (e: Exception) {
        throw FalhaDeDados.SemConexao(e)
    }
}
