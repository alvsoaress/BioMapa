package org.example.biomapa.domain.model

// Entidade do domínio: não sabe de JSON, de banco nem de tela. O formato do backend fica em data/remote/PlantaDto.
data class Planta(
    val id: Int? = null,
    val userId: String,
    val nome: String,
    val localizacao: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val propriedadesMedicas: String,
    val fotoUrl: String? = null,
)
