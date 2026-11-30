package org.example.biomapa.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.example.biomapa.domain.model.Planta

// Formato da tabela "plantas" no Supabase (PostgREST). Só a camada de dados conhece estes nomes de coluna.
@Serializable
data class PlantaDto(
    val id: Int? = null,
    @SerialName("user_id")
    val userId: String,
    val nome: String,
    val localizacao: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    @SerialName("propriedades_medicas")
    val propriedadesMedicas: String,
    @SerialName("foto_url")
    val fotoUrl: String? = null,
)

fun PlantaDto.paraDominio(): Planta =
    Planta(
        id = id,
        userId = userId,
        nome = nome,
        localizacao = localizacao,
        latitude = latitude,
        longitude = longitude,
        propriedadesMedicas = propriedadesMedicas,
        fotoUrl = fotoUrl,
    )

fun Planta.paraDto(): PlantaDto =
    PlantaDto(
        id = id,
        userId = userId,
        nome = nome,
        localizacao = localizacao,
        latitude = latitude,
        longitude = longitude,
        propriedadesMedicas = propriedadesMedicas,
        fotoUrl = fotoUrl,
    )
