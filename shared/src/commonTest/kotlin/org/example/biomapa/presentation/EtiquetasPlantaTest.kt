@file:Suppress("SpellCheckingInspection")

package org.example.biomapa.presentation

import org.example.biomapa.domain.model.Planta
import kotlin.test.Test
import kotlin.test.assertEquals

class EtiquetasPlantaTest {
    @Test
    fun etiquetasSaemDoTextoDePropriedades() {
        assertEquals(listOf("Digestiva"), etiquetasDaPlanta("Auxilia na digestão."))
        assertEquals(
            listOf("Anti-inflamatória", "Cicatrizante"),
            etiquetasDaPlanta("Anti-inflamatória e cicatrizante."),
        )
    }

    @Test
    fun textoSemRadicalConhecidoNaoGeraEtiqueta() {
        assertEquals(emptyList(), etiquetasDaPlanta("Folhas largas e verdes."))
    }

    @Test
    fun limitaATresEtiquetas() {
        assertEquals(3, etiquetasDaPlanta("Calmante, digestiva, cicatrizante e expectorante").size)
    }

    @Test
    fun buscaFiltraPorNomeLocalOuPropriedade() {
        val boldo = Planta(id = 1, userId = "u", nome = "Boldo", localizacao = "Setor de Aulas II", propriedadesMedicas = "Digestiva")
        val erva = Planta(id = 2, userId = "u", nome = "Erva-cidreira", localizacao = "Biblioteca", propriedadesMedicas = "Calmante")
        val plantas = listOf(boldo, erva)

        assertEquals(plantas, filtrarPlantas(plantas, "  "))
        assertEquals(listOf(boldo), filtrarPlantas(plantas, "bol"))
        assertEquals(listOf(erva), filtrarPlantas(plantas, "BIBLIO"))
        assertEquals(listOf(erva), filtrarPlantas(plantas, "calm"))
    }
}
