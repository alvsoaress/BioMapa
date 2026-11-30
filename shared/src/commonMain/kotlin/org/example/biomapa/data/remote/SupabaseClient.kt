package org.example.biomapa.data.remote

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import org.example.biomapa.BuildKonfig

// Usado só para a autenticação; as plantas vão pelo Ktor Client (PlantaApi).
fun criarSupabaseClient(
    url: String = BuildKonfig.SUPABASE_URL,
    chave: String = BuildKonfig.SUPABASE_ANON_KEY,
): SupabaseClient =
    createSupabaseClient(supabaseUrl = url, supabaseKey = chave) {
        install(Auth)
    }
