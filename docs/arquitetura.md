# Arquitetura do BioMapa

O app é Kotlin Multiplatform com Compose Multiplatform. Quase todo o código fica em `shared/src/commonMain`, dividido em três camadas. As dependências apontam sempre para o domínio.

## Camadas

```mermaid
flowchart TB
    subgraph presentation["presentation (Compose + ViewModel)"]
        telas["Telas @Composable<br/>HomeScreen, CreatePlantScreen,<br/>DetalhePlantaScreen, AuthScreen"]
        vms["ViewModels<br/>HomeViewModel, CadastroViewModel,<br/>DetalheViewModel, AuthViewModel"]
        telas -- "eventos (funções)" --> vms
        vms -- "StateFlow&lt;estado imutável&gt;" --> telas
    end

    subgraph domain["domain (Kotlin puro)"]
        modelo["Planta, ListaDePlantas"]
        falhas["FalhaDeDados<br/>SemConexao · RespostaInvalida · AutenticacaoRecusada"]
        contratos["interfaces PlantaRepository, AuthRepository"]
        validacao["validarPlanta, isEmailValid"]
    end

    subgraph data["data (Ktor, DataStore, Supabase Auth)"]
        repo["PlantaRepositoryImpl"]
        api["PlantaApi (Ktor Client)<br/>PlantaDto ⇄ Planta"]
        cache["DataStoreCacheDePlantas"]
        auth["SupabaseAuthRepository"]
        repo --> api
        repo --> cache
    end

    vms --> contratos
    repo -. implementa .-> contratos
    auth -. implementa .-> contratos
    api --> backend[("Supabase<br/>PostgREST /rest/v1/plantas")]
    cache --> arquivo[("biomapa.preferences_pb<br/>na pasta da plataforma")]
    di["di/AppModule.kt (Koin)"] -. monta .-> repo
    di -. monta .-> vms
```

| Pacote | O que tem | O que **não** importa |
|---|---|---|
| `domain` | Entidades, falhas com nome, interfaces dos repositórios, validação | Compose, Ktor, DataStore, Koin, kotlinx.serialization |
| `data` | `PlantaDto` e a conversão, `PlantaApi` (Ktor), `CacheDePlantas` (DataStore), `PlantaRepositoryImpl`, `SupabaseAuthRepository` | Compose |
| `presentation` | ViewModels, estados selados, telas e componentes | Ktor, DataStore, Supabase |
| `di` | Os módulos Koin, `dadosModule(pasta)` e `apresentacaoModule` | — |

Código específico de plataforma (`expect`/`actual`):

- `motorHttp()`: motor do Ktor. OkHttp no Android, CIO no desktop, Darwin no iOS.
- Pasta da cópia local: cada ponto de entrada chama `iniciarKoin(pasta)` com `filesDir` (Android), `~/.biomapa` (desktop) ou `Documents` (iOS).
- Mapas: osmdroid no Android, mapa ilustrado no desktop e no iOS.

O endereço do backend é o mesmo em todas as plataformas, porque o Supabase está na nuvem e não em `localhost`. Por isso ele vem do `local.properties` via BuildKonfig, e não de um `expect`/`actual`.

## O caminho de um dado, do backend até a tela

1. A `HomeScreen` aparece e chama `viewModel.carregar()`.
2. O `HomeViewModel` emite `EstadoDaLista.Carregando` e, no `viewModelScope`, chama `PlantaRepository.listar()`.
3. O `PlantaRepositoryImpl` chama `PlantaApi.listar()`, que faz `GET /rest/v1/plantas` com o Ktor Client (`expectSuccess = true`, `ignoreUnknownKeys = true`) e recebe `List<PlantaDto>`.
4. Se a resposta chegou, o repositório guarda a lista no DataStore e converte cada DTO em `Planta` (`paraDominio()`).
5. Se alguma exceção do Ktor escapou, `traduzindoFalhas` a troca por `FalhaDeDados`. Um status 4xx/5xx ou um JSON fora do formato vira `RespostaInvalida`. Uma falha antes de haver resposta (sem rede, DNS, tempo esgotado) vira `SemConexao`.
6. Em `SemConexao`, o repositório devolve a cópia do DataStore com `desatualizada = true`. Se nada foi guardado, repassa a falha.
7. O ViewModel transforma o resultado em `Sucesso`, `Vazio` ou `Erro`. A tela faz um `when` sem `else` e desenha o estado: lista, convite para registrar, ou mensagem com **Tentar de novo**. Uma lista desatualizada vem com um aviso.

## Por que o estado está em ViewModel com StateFlow

- **O estado sobrevive à tela.** Rotação, troca de tema e volta pela navegação recriam os `@Composable`, mas não o ViewModel, que fica ligado à entrada da pilha de navegação. Com `remember`, a lista e o formulário seriam perdidos e a busca no backend refeita.
- **Uma fonte de verdade, só de leitura para a tela.** Cada ViewModel tem um `MutableStateFlow` privado e expõe um `StateFlow` de uma `data class` imutável. A tela lê com `collectAsStateWithLifecycle()`, que para de coletar quando o app vai para o fundo, e só conversa com o ViewModel chamando funções (`salvar()`, `tentarDeNovo()`, `alterarBusca()`).
- **Classe selada para os estados da tela.** `EstadoDaLista` e `EstadoDoDetalhe` são `sealed interface`. Como a tela usa `when` sem `else`, um estado novo deixa de compilar até ganhar aparência.
- **Testável sem tela e sem rede.** Os ViewModels recebem os repositórios pelo construtor (Koin), então os testes passam um dublê e verificam a sequência de estados com Turbine em tempo virtual.

**Alternativas descartadas.**

- *Estado em `remember` nas telas*: era o que tínhamos na Sprint 1. As telas chamavam o repositório direto, e um erro de rede virava lista vazia.
- *MVI com uma classe de "intenções"*: seria mais cerimônia do que o app precisa, com quatro telas e poucos eventos.
- *`mutableStateOf` dentro do ViewModel*: prende o ViewModel ao runtime do Compose e é menos natural de testar do que um `Flow`.

## Por que DataStore para a cópia local

O que precisa sobreviver ao fechamento do app é a última lista recebida do backend, para ser mostrada sem rede. É uma única lista lida inteira e trocada inteira a cada resposta. O DataStore Preferences guarda isso como um JSON em uma chave, funciona em Android, desktop e iOS com o mesmo código, e não exige esquema nem migrações.

**Alternativas descartadas.**

- *Room / SQLDelight*: valeriam a pena com consultas, filtros no banco ou edição offline. Hoje a busca é feita em memória sobre algumas dezenas de plantas, então seria um banco com uma tabela e uma consulta.
- *Arquivo JSON escrito à mão*: o DataStore já resolve a escrita atômica e o acesso concorrente.

**Escopo da cópia local.** O app guarda a lista, e o detalhe de uma planta também abre a partir dela sem rede. O cadastro de uma planta nova precisa de rede. Se falhar, os dados digitados continuam no formulário e a tela mostra um aviso.

## Por que Ktor direto, e Supabase só para o login

As plantas passam pelo Ktor Client chamando o PostgREST do Supabase (`/rest/v1/plantas`). Assim controlamos o DTO, o `expectSuccess`, o `ignoreUnknownKeys` e, principalmente, a tradução das exceções em falhas com nome. Com o `postgrest-kt`, todas as falhas chegavam como exceções da biblioteca, e a tela não sabia distinguir "sem rede" de "servidor recusou". O login continua com o `gotrue-kt`, que cuida da sessão e da renovação do token. O token da sessão vai no cabeçalho `Authorization` das chamadas do Ktor.

## Login e regras de acesso

A sessão do Supabase fica salva no aparelho. Ao abrir, o `SessaoViewModel` espera essa sessão ser restaurada (`awaitInitialization`) e só então escolhe a primeira tela: login ou Home. Sem isso, o app pediria login a cada abertura, e não abriria sem rede.

Sem rede, uma sessão salva com token vencido continua valendo (`SessionStatus.NetworkError`), e a Home abre com a cópia local. Sair apaga a sessão local mesmo sem conseguir avisar o servidor.

No banco, as regras de RLS (`supabase/migrations/20261130000000_politicas_plantas.sql`) deixam quem está logado ler todas as plantas, mas cadastrar só em seu próprio nome (`auth.uid() = user_id`). A chave anon que vai dentro do app, sozinha, não lê nem grava nada.

## Testes

| Onde | O quê |
|---|---|
| `commonTest/presentation` | ViewModels com Turbine, `runTest` e `StandardTestDispatcher(testScheduler)` como `Main`, com dublês dos repositórios |
| `commonTest/data` | `PlantaRepositoryImpl` com `MockEngine`: conversão do DTO, 500, JSON inválido, sem conexão com e sem cópia local |
| `commonTest/di` | Os módulos Koin montam os repositórios e os ViewModels |
| `jvmTest/data/local` | DataStore real em pasta temporária: o que foi guardado sobrevive a "reabrir o app" |
| `jvmTest/presentation` | Interface com `runComposeUiTest`: Home (sucesso, vazio, erros, desatualizada, carregando), cadastro inválido e válido, detalhe com erro, login levando à Home, navegação da Home para o detalhe |
