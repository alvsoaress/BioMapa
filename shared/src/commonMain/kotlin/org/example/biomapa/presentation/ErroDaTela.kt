package org.example.biomapa.presentation

import org.example.biomapa.domain.falha.FalhaDeDados

enum class TipoDeErro {
    SEM_CONEXAO,
    RESPOSTA_INVALIDA,
}

// O que a tela de erro mostra. Cada falha do domínio tem o seu texto.
data class ErroDaTela(
    val tipo: TipoDeErro,
    val titulo: String,
    val mensagem: String,
)

fun FalhaDeDados.paraErroDaTela(): ErroDaTela =
    when (this) {
        is FalhaDeDados.SemConexao ->
            ErroDaTela(
                tipo = TipoDeErro.SEM_CONEXAO,
                titulo = "Sem conexão",
                mensagem = "Não conseguimos falar com o servidor. Confira sua internet e tente de novo.",
            )
        is FalhaDeDados.RespostaInvalida, is FalhaDeDados.AutenticacaoRecusada ->
            ErroDaTela(
                tipo = TipoDeErro.RESPOSTA_INVALIDA,
                titulo = "O servidor respondeu com erro",
                mensagem = "Recebemos uma resposta que o app não entende. Tente de novo em instantes.",
            )
    }
