package org.example.biomapa.domain.model

// Resultado da listagem. desatualizada = true quando veio da cópia local porque o backend não respondeu.
data class ListaDePlantas(
    val plantas: List<Planta>,
    val desatualizada: Boolean = false,
)
