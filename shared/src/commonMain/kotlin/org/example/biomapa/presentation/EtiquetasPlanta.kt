@file:Suppress("SpellCheckingInspection")

package org.example.biomapa.presentation

import org.example.biomapa.domain.model.Planta

// A planta não guarda etiquetas: elas são tiradas do texto de propriedades medicinais,
// procurando radicais conhecidos ("calmant" → Calmante). Sem nenhum, a lista fica vazia.
private val RadicaisDeEtiqueta =
    listOf(
        "calmant" to "Calmante",
        "digest" to "Digestiva",
        "inflamat" to "Anti-inflamatória",
        "cicatriz" to "Cicatrizante",
        "ansie" to "Ansiolítica",
        "ansiol" to "Ansiolítica",
        "antissép" to "Antisséptica",
        "antisep" to "Antisséptica",
        "expector" to "Expectorante",
        "diurét" to "Diurética",
        "diuret" to "Diurética",
        "analgés" to "Analgésica",
        "dor" to "Analgésica",
        "antioxid" to "Antioxidante",
        "febr" to "Antitérmica",
        "uso popular" to "Uso popular",
        "popular" to "Uso popular",
    )

private const val MaximoDeEtiquetas = 3

fun etiquetasDaPlanta(propriedades: String): List<String> {
    val texto = propriedades.lowercase()
    return RadicaisDeEtiqueta
        .filter { (radical, _) -> Regex("\\b${Regex.escape(radical)}").containsMatchIn(texto) }
        .map { it.second }
        .distinct()
        .take(MaximoDeEtiquetas)
}

// Busca da Home: nome, referência de local ou propriedades, sem diferenciar maiúsculas.
fun filtrarPlantas(
    plantas: List<Planta>,
    busca: String,
): List<Planta> {
    val termo = busca.trim().lowercase()
    if (termo.isEmpty()) return plantas
    return plantas.filter { planta ->
        planta.nome.lowercase().contains(termo) ||
            planta.localizacao.lowercase().contains(termo) ||
            planta.propriedadesMedicas.lowercase().contains(termo)
    }
}
