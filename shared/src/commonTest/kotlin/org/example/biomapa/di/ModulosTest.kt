package org.example.biomapa.di

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.gotrue.MemoryCodeVerifierCache
import io.github.jan.supabase.gotrue.MemorySessionManager
import org.example.biomapa.data.PlantaRepositoryImpl
import org.example.biomapa.data.remote.SupabaseAuthRepository
import org.example.biomapa.domain.repository.AuthRepository
import org.example.biomapa.domain.repository.PlantaRepository
import org.example.biomapa.presentation.HomeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class ModulosTest {
    // O plugin de Auth do Supabase usa Dispatchers.Main ao iniciar (no Android, o Looper, que não existe no teste).
    @BeforeTest
    fun trocarMain() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun restaurarMain() = Dispatchers.resetMain()

    // Substitui o cliente para o teste não depender das chaves do local.properties (vazias no CI)
    // nem do Context do Android, que o Supabase usa para guardar a sessão.
    private val clienteDeTeste =
        module {
            single {
                createSupabaseClient("https://teste.supabase.co", "chave-de-teste") {
                    install(Auth) {
                        sessionManager = MemorySessionManager()
                        codeVerifierCache = MemoryCodeVerifierCache()
                        autoLoadFromStorage = false
                        alwaysAutoRefresh = false
                    }
                }
            }
        }

    @Test
    fun modulosMontamRepositoriosEViewModels() {
        val koin = koinApplication { modules(dadosModule("pasta-de-teste"), apresentacaoModule, clienteDeTeste) }.koin

        assertIs<PlantaRepositoryImpl>(koin.get<PlantaRepository>())
        assertIs<SupabaseAuthRepository>(koin.get<AuthRepository>())
        // HomeViewModel não carrega nada no construtor, então dá para criá-lo sem Dispatchers.Main.
        assertIs<HomeViewModel>(koin.get<HomeViewModel>())
    }
}
