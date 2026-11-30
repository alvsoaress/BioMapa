package org.example.biomapa

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import org.example.biomapa.di.iniciarKoin
import org.example.biomapa.presentation.App
import java.io.File

fun main() {
    // No desktop a cópia local fica em ~/.biomapa.
    val pastaDeDados = File(System.getProperty("user.home"), ".biomapa").apply { mkdirs() }
    iniciarKoin(pastaDeDados.absolutePath)
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "BioMapa",
        ) {
            App()
        }
    }
}