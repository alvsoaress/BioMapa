# BioMapa 🌿

Plataforma colaborativa de mapeamento botânico do campus da UFRN. Estudantes cadastram plantas com foto, localização no mapa, descrição e propriedades medicinais, e consultam o que a comunidade já registrou.

Projeto da disciplina de Sistemas Móveis (2026.2), em Kotlin Multiplatform com Compose Multiplatform. O alvo principal é Android; o alvo desktop é usado para desenvolvimento rápido com Hot Reload.

## Vídeos das sprints

| Sprint | Entrega | Vídeo |
| --- | --- | --- |
| Sprint 0 | Proposta e apresentação do MVP | [Assistir no YouTube](https://youtu.be/i0fONSxesc8) |
| Sprint 1 | Telas do MVP, navegação tipada, tema e CI | [Assistir no Google Drive](https://drive.google.com/file/d/1xZqimgUg3yWvKZNFqtcjXLqjiGIVT8Mo/view?usp=sharing) |
| Sprint 2 | ViewModel, camadas, dados reais, modo offline e testes | [Assistir no Youtube](https://youtu.be/qSSYAcATjvY)|

## O que já foi entregue

**Sprint 2 (final)**
- Estado de cada tela num ViewModel multiplataforma com `StateFlow`; as telas só leem o estado e chamam funções
- Camadas `domain`, `data` e `presentation` em `commonMain`, montadas com Koin; o domínio não importa Compose, Ktor, DataStore nem Koin
- Estados carregando, vazio, sucesso e erro como classe selada, tratados num `when` sem `else`
- Plantas vindas do Supabase pelo Ktor Client, com `PlantaDto` separado da entidade `Planta`
- Falta de conexão e resposta inválida com mensagem e tela próprias, e botão **Tentar de novo**
- Cópia local com DataStore: sem rede, o app abre com a última lista e avisa que ela pode estar desatualizada
- Testes de ViewModel (Turbine), de repositório (`MockEngine`), de persistência e de interface (`runComposeUiTest`), rodando no CI
- [Arquitetura documentada](docs/arquitetura.md) e APK de debug na [página de releases](https://github.com/alvsoaress/BioMapa/releases)

**Sprint 1**
- Telas: Login, Home com mapa das plantas, Nova Descoberta (cadastro de planta) e Detalhe da planta
- Navegação com Navigation Compose e rotas tipadas (`@Serializable`), com passagem de ID para o detalhe e deep link `biomapa://planta`
- Tema Material 3 claro e escuro
- CI no GitHub Actions: compilação, ktlint e detekt

## Documentação

- [Proposta do produto](docs/proposta.md): visão, MVP, backlog e decisões técnicas
- [Arquitetura](docs/arquitetura.md): diagrama das camadas, caminho de um dado e justificativas de estado e persistência
- [Acessibilidade](docs/acessibilidade.md)
- [Uso de IA](docs/uso-de-ia.md)

## Estrutura do projeto

- [`/shared`](./shared/src): código compartilhado entre as plataformas
  - [`commonMain`](./shared/src/commonMain/kotlin/org/example/biomapa): `domain`, `data`, `presentation` e `di` (detalhes em [arquitetura.md](docs/arquitetura.md))
  - `commonTest` e `jvmTest`: testes de ViewModel, repositório, persistência e interface
- [`/androidApp`](./androidApp): ponto de entrada do app Android
- [`/desktopApp`](./desktopApp): ponto de entrada do app desktop (JVM)
- [`/iosApp`](./iosApp/iosApp): ponto de entrada do app iOS

## Como rodar

### Pré-requisitos

- JDK 17 ou mais novo. O Gradle baixa sozinho a versão que o projeto usa.
- Para o Android: Android Studio (ou o Android SDK com `sdk.dir` no `local.properties`) e um emulador ou aparelho.
- Para o desktop, nada além do JDK.

### Apontar para o backend

O app usa um projeto Supabase. Crie (ou complete) o arquivo `local.properties` na raiz do repositório. Ele não vai para o Git.

```properties
SUPABASE_URL=https://<seu-projeto>.supabase.co
SUPABASE_ANON_KEY=<chave anon pública do projeto>
```

Os dois valores ficam no painel do Supabase, em *Project Settings → API*. O banco precisa da tabela `plantas`. A coluna de coordenadas e as regras de acesso (RLS) estão em [`supabase/migrations`](supabase/migrations); rode os arquivos no *SQL Editor*, em ordem.

Para entrar no app, use uma conta criada pela própria tela de cadastro ou em *Authentication → Users → Add user*, marcando **Auto Confirm User**. Só quem está logado lê e cadastra plantas.

Sem essas chaves, o app compila e abre, mas a Home mostra o estado de erro, já que não há servidor para chamar.

### Rodar o app

- Desktop: `./gradlew :desktopApp:run` (com Hot Reload: `./gradlew :desktopApp:hotRun --auto`)
- Android: `./gradlew :androidApp:installDebug` com um emulador aberto. Para só gerar o APK, use `./gradlew :androidApp:assembleDebug`; ele sai em `androidApp/build/outputs/apk/debug/`.
- Sem compilar: baixe o APK de debug da [última release](https://github.com/alvsoaress/BioMapa/releases/latest).
- iOS: abrir a pasta [`/iosApp`](./iosApp) no Xcode e rodar por lá.

Para ver o modo offline, abra o app com internet, feche, ligue o modo avião e abra de novo. A lista volta com o aviso de que pode estar desatualizada.

## Testes e qualidade

- Todos os testes no desktop (ViewModel, repositório, persistência e interface): `./gradlew :shared:jvmTest`
- Testes comuns no host Android: `./gradlew :shared:testAndroidHostTest`
- Lint e análise estática: `./gradlew ktlintCheck detekt`

No Linux, os testes de interface precisam de `libgl1 libegl1 libfontconfig1`, que o CI instala antes de rodar.

## Equipe

| Nome | Papel |
| --- | --- |
| Álvaro Soares dos Santos | Product Owner e desenvolvedor |
| Mário Luiz da Silva Junior | Product Owner e desenvolvedor |
| Ian Mendes Fernandes do Nascimento | Product Owner e desenvolvedor |
