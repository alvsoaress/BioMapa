package org.example.biomapa.data.remote

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp

actual fun motorHttp(): HttpClientEngine = OkHttp.create()
