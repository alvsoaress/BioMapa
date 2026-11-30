package org.example.biomapa.di

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.auth
import org.example.biomapa.BuildKonfig
import org.example.biomapa.data.PlantaRepositoryImpl
import org.example.biomapa.data.local.CacheDePlantas
import org.example.biomapa.data.local.DataStoreCacheDePlantas
import org.example.biomapa.data.local.criarDataStore
import org.example.biomapa.data.remote.PlantaApi
import org.example.biomapa.data.remote.SupabaseAuthRepository
import org.example.biomapa.data.remote.criarHttpClient
import org.example.biomapa.data.remote.criarSupabaseClient
import org.example.biomapa.data.remote.motorHttp
import org.example.biomapa.domain.repository.AuthRepository
import org.example.biomapa.domain.repository.PlantaRepository
import org.example.biomapa.presentation.AuthViewModel
import org.example.biomapa.presentation.CadastroViewModel
import org.example.biomapa.presentation.DetalheViewModel
import org.example.biomapa.presentation.HomeViewModel
import org.example.biomapa.presentation.SessaoViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import org.koin.mp.KoinPlatform

// Camada de dados: clientes, cópia local e as implementações dos repositórios.
fun dadosModule(pastaDeDados: String): Module =
    module {
        single { criarSupabaseClient() }
        single {
            // O cliente do Supabase só é buscado quando uma requisição precisa do token da sessão.
            val escopo = this
            criarHttpClient(
                motor = motorHttp(),
                urlBase = BuildKonfig.SUPABASE_URL,
                chave = BuildKonfig.SUPABASE_ANON_KEY,
                tokenDaSessao = { escopo.get<SupabaseClient>().auth.currentAccessTokenOrNull() },
            )
        }
        single { PlantaApi(get()) }
        single { criarDataStore(pastaDeDados) }
        single<CacheDePlantas> { DataStoreCacheDePlantas(get()) }
        single<PlantaRepository> { PlantaRepositoryImpl(get(), get()) }
        single<AuthRepository> { SupabaseAuthRepository(get()) }
    }

// Apresentação: os ViewModels recebem os repositórios pelo construtor.
val apresentacaoModule: Module =
    module {
        viewModelOf(::HomeViewModel)
        viewModelOf(::CadastroViewModel)
        viewModelOf(::AuthViewModel)
        viewModelOf(::SessaoViewModel)
        viewModel { (plantaId: Int) -> DetalheViewModel(plantaId, get()) }
    }

/**
 * Chamado no ponto de entrada de cada plataforma, que informa onde guardar os arquivos
 * (filesDir no Android). No Android a Activity pode ser recriada, por isso a checagem.
 */
fun iniciarKoin(pastaDeDados: String) {
    if (KoinPlatform.getKoinOrNull() == null) {
        startKoin { modules(dadosModule(pastaDeDados), apresentacaoModule) }
    }
}
