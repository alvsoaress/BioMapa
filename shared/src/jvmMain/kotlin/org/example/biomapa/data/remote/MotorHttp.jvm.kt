package org.example.biomapa.data.remote

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.cio.CIO

actual fun motorHttp(): HttpClientEngine = CIO.create()
