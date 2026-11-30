package org.example.biomapa.domain.falha

// Falhas com nome que a camada de dados pode lançar. As exceções do Ktor e do Supabase não passam daqui:
// o repositório as traduz, e o ViewModel escolhe uma mensagem para cada uma.
sealed class FalhaDeDados(
    mensagem: String,
    causa: Throwable? = null,
) : Exception(mensagem, causa) {
    // O backend não foi alcançado: sem rede, DNS, tempo esgotado, conexão recusada.
    class SemConexao(
        causa: Throwable? = null,
    ) : FalhaDeDados("Sem conexão com o servidor", causa)

    // O backend respondeu, mas com status de erro (4xx/5xx) ou com um corpo fora do formato esperado.
    class RespostaInvalida(
        causa: Throwable? = null,
    ) : FalhaDeDados("Resposta inválida do servidor", causa)

    // O servidor recusou o login ou o cadastro da conta.
    class AutenticacaoRecusada(
        causa: Throwable? = null,
    ) : FalhaDeDados("Autenticação recusada", causa)
}
