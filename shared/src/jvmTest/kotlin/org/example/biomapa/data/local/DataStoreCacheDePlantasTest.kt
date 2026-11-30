package org.example.biomapa.data.local

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.runTest
import okio.Path.Companion.toOkioPath
import org.example.biomapa.data.remote.PlantaDto
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DataStoreCacheDePlantasTest {
    private val arquivo = Files.createTempDirectory("biomapa").resolve(ARQUIVO_DATASTORE).toFile()

    // Cada "abertura do app" usa um DataStore novo sobre o mesmo arquivo.
    private suspend fun <T> abrirApp(uso: suspend (CacheDePlantas) -> T): T {
        val escopo = CoroutineScope(Dispatchers.IO + SupervisorJob())
        val dataStore = PreferenceDataStoreFactory.createWithPath(scope = escopo) { arquivo.toOkioPath() }
        return try {
            uso(DataStoreCacheDePlantas(dataStore))
        } finally {
            escopo.cancel()
        }
    }

    @Test
    fun semNadaGuardadoDevolveNull() =
        runTest {
            assertNull(abrirApp { it.ler() })
        }

    @Test
    fun plantasGuardadasSobrevivemAoFechamentoDoApp() =
        runTest {
            val boldo = PlantaDto(id = 1, userId = "u1", nome = "Boldo", localizacao = "Setor II", propriedadesMedicas = "Digestiva")
            abrirApp { it.salvar(listOf(boldo)) }

            assertEquals(listOf(boldo), abrirApp { it.ler() })
        }
}
