package org.example.biomapa

import androidx.compose.ui.window.ComposeUIViewController
import kotlinx.cinterop.ExperimentalForeignApi
import org.example.biomapa.di.iniciarKoin
import org.example.biomapa.presentation.App
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    iniciarKoin(pastaDeDocumentos())
    return ComposeUIViewController { App() }
}

// No iOS a cópia local fica na pasta Documents do app.
@OptIn(ExperimentalForeignApi::class)
private fun pastaDeDocumentos(): String =
    requireNotNull(
        NSFileManager.defaultManager
            .URLForDirectory(NSDocumentDirectory, NSUserDomainMask, null, true, null)
            ?.path,
    )
