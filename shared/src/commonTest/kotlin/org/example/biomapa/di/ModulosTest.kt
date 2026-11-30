package org.example.biomapa.di

import org.example.biomapa.data.PlantaRepositoryImpl
import org.example.biomapa.domain.repository.AuthRepository
import org.example.biomapa.domain.repository.PlantaRepository
import org.example.biomapa.dubles.AuthRepositoryFalso
import org.example.biomapa.presentation.HomeViewModel
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertIs

class ModulosTest {
    // O cliente do Supabase (só usado no login) não é criado aqui: no host Android o plugin de Auth
    // usa o Looper principal, que não existe nos testes. O resto dos módulos é o de produção.
    private val authDeTeste =
        module {
            single<AuthRepository> { AuthRepositoryFalso() }
        }

    @Test
    fun modulosMontamRepositoriosEViewModels() {
        val koin = koinApplication { modules(dadosModule("pasta-de-teste"), apresentacaoModule, authDeTeste) }.koin

        assertIs<PlantaRepositoryImpl>(koin.get<PlantaRepository>())
        // HomeViewModel não carrega nada no construtor, então dá para criá-lo sem Dispatchers.Main.
        assertIs<HomeViewModel>(koin.get<HomeViewModel>())
    }
}
