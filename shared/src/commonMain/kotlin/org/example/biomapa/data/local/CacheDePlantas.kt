package org.example.biomapa.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import okio.Path.Companion.toPath
import org.example.biomapa.data.remote.JsonDoBackend
import org.example.biomapa.data.remote.PlantaDto

// Cópia local da última lista recebida do backend, para o app abrir sem rede.
interface CacheDePlantas {
    suspend fun salvar(plantas: List<PlantaDto>)

    // null quando nada foi guardado ainda.
    suspend fun ler(): List<PlantaDto>?
}

private val CHAVE_PLANTAS = stringPreferencesKey("plantas_json")
private val serializadorDaLista = ListSerializer(PlantaDto.serializer())

const val ARQUIVO_DATASTORE = "biomapa.preferences_pb"

// A pasta vem de cada plataforma (filesDir no Android, ~/.biomapa no desktop, Documents no iOS).
fun criarDataStore(pastaDeDados: String): DataStore<Preferences> =
    PreferenceDataStoreFactory.createWithPath(
        produceFile = { "$pastaDeDados/$ARQUIVO_DATASTORE".toPath() },
    )

class DataStoreCacheDePlantas(
    private val dataStore: DataStore<Preferences>,
    private val json: Json = JsonDoBackend,
) : CacheDePlantas {
    override suspend fun salvar(plantas: List<PlantaDto>) {
        val texto = json.encodeToString(serializadorDaLista, plantas)
        dataStore.edit { it[CHAVE_PLANTAS] = texto }
    }

    override suspend fun ler(): List<PlantaDto>? {
        val texto = dataStore.data.first()[CHAVE_PLANTAS] ?: return null
        // Uma cópia corrompida vale o mesmo que nenhuma cópia.
        return try {
            json.decodeFromString(serializadorDaLista, texto)
        } catch (e: SerializationException) {
            null
        } catch (e: IllegalArgumentException) {
            null
        }
    }
}
