# Pendências Diárias: Organização e Liquidação de Pendências com Limite WIP

Aplicativo Android, feito em **Kotlin** e **Jetpack Compose**, para organizar e resolver as pendências do dia a dia: tarefas acadêmicas, compromissos pessoais, manutenção da casa e demandas profissionais.

A ideia central é **não acumular tarefas inacabadas**. Cada contexto (Estudos/Trabalho, Casa/Pessoal e Urgências) tem uma **capacidade máxima de pendências ativas ao mesmo tempo**, o chamado limite WIP (*Work In Progress*). Quando o contexto lota, o app pede que você conclua algo antes de começar uma nova. Um painel em tempo real mostra o progresso de cada contexto e pinta de **verde, amarelo ou vermelho** o que está perto de vencer ou já atrasou.

| | |
|---|---|
| **Protótipo no Figma** | [Abrir protótipo](https://www.figma.com/design/kaSXXZAV5AapLqYgHum9qq/Pendencias-Diarias?node-id=6-55) |

## Capturas de tela

Telas do app rodando num Samsung Galaxy A54 (Android 16).

| Login | Cadastro | Painel | Painel (atrasos e próximos vencimentos) |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/login.png" width="200" alt="Tela de login"> | <img src="docs/screenshots/cadastro.png" width="200" alt="Tela de cadastro"> | <img src="docs/screenshots/painel.png" width="200" alt="Painel com resumo operacional e carga por contexto"> | <img src="docs/screenshots/painel-urgencias.png" width="200" alt="Painel com Urgências esgotada e próximos vencimentos"> |

| Nova pendência (capacidade esgotada) | Validação dos campos | Capacidade diária | Lista de pendências | Filtro e troca de status |
|:---:|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/nova-pendencia.png" width="160" alt="Nova pendência com aviso de capacidade esgotada"> | <img src="docs/screenshots/validacao.png" width="160" alt="Mensagens de validação no cadastro de pendência"> | <img src="docs/screenshots/capacidade.png" width="160" alt="Ajuste da capacidade diária por contexto"> | <img src="docs/screenshots/lista.png" width="160" alt="Lista de pendências com filtros"> | <img src="docs/screenshots/filtro-status.png" width="160" alt="Filtro por prioridade Alta e menu de status"> |

---

## Sumário

1. [Proposta de valor](#1-proposta-de-valor)
2. [Funcionalidades](#2-funcionalidades)
3. [Tecnologias](#3-tecnologias)
4. [Arquitetura MVVM](#4-arquitetura-mvvm)
5. [Estrutura de pastas](#5-estrutura-de-pastas)
6. [Persistência (Room)](#6-persistência-room)
7. [Regras de negócio](#7-regras-de-negócio)
8. [Como executar](#8-como-executar)
9. [Testes](#9-testes)
10. [Autor](#10-autor)

---

## 1. Proposta de valor

Listas de tarefas comuns aceitam qualquer quantidade de itens, e é fácil começar dez coisas e terminar nenhuma. O Pendências Diárias trata isso com quatro ideias:

| Problema | Como o app resolve |
|---|---|
| "Comecei coisa demais e não termino nada." | **Limite WIP por contexto**: no máximo 3 em Estudos/Trabalho, 4 em Casa/Pessoal e 2 em Urgências (valores ajustáveis). |
| "Esqueci que aquilo vencia hoje." | **Alertas por cor**: verde no prazo, amarelo faltando 24 horas ou menos, vermelho quando o prazo estoura. As cores mudam sozinhas com o passar do tempo. |
| "Anotar tarefa dá trabalho." | **Cadastro rápido**: título, contexto, prioridade, prazo (com atalhos Hoje, Amanhã e Em 7 dias) e status numa única tela. |
| "Estou dando conta?" | **Resumo operacional**: pendências abertas, concluídas na semana e taxa de resolução. |

## 2. Funcionalidades

| Funcionalidade | Descrição |
|---|---|
| **Autenticação** | Cadastro e login com e-mail e senha pelo **Firebase Authentication**. A sessão fica salva: ao reabrir o app, o usuário já entra no painel. Os erros do Firebase são traduzidos para português. |
| **Capacidade diária por contexto** | Tela com botões **-** e **+** para definir o limite de pendências ativas de cada contexto (de 1 a 10). Mostra quantas estão ativas agora e avisa se o novo limite ficar abaixo disso. |
| **Cadastro rápido de pendências** | Título objetivo, contexto obrigatório, prioridade (Alta, Média ou Baixa), prazo (data e hora) e status (Pendente, Em andamento ou Concluída). Os chips de contexto mostram a ocupação (ex.: `Urgências 2/2`) e o aviso de capacidade esgotada aparece assim que o contexto é escolhido. |
| **Edição e exclusão** | Tocar numa pendência abre o mesmo formulário para editar ou excluir (com confirmação). |
| **Troca rápida de status** | Cada card tem um chip de status que abre um menu: dá para marcar como Em andamento ou Concluída sem abrir o formulário. |
| **Painel de carga e urgência** | Para cada contexto: vagas ocupadas, barra de progresso com o percentual de concluídas e alerta colorido com o número de pendências atrasadas e vencendo em 24 horas. Logo abaixo, os próximos vencimentos. |
| **Resumo operacional global** | Total de pendências abertas, concluídas na semana (desde segunda-feira) e taxa percentual de resolução, além de selos de alerta com atrasadas e próximas do vencimento. |
| **Filtros rápidos** | Tela com todas as pendências, filtráveis por status e por prioridade, ordenadas das mais urgentes para as menos urgentes. |
| **Validação e persistência** | Títulos vazios, curtos demais ou sem letras são rejeitados, assim como prazos no passado ou a mais de 2 anos. Os dados ficam no **Room Database**, separados por usuário. |

## 3. Tecnologias

| Área | Tecnologia |
|---|---|
| Linguagem | Kotlin |
| Interface | Jetpack Compose + Material 3 |
| Arquitetura | MVVM (Model-View-ViewModel) |
| Estado reativo | `StateFlow` + `collectAsStateWithLifecycle` |
| Navegação | Navigation Compose (com argumentos na rota) |
| Autenticação | Firebase Authentication (e-mail/senha) |
| Persistência | Room Database (SQLite) com `Flow` |
| Assíncrono | Kotlin Coroutines |
| Testes | JUnit 4 |
| Requisitos | Android 8.0 (API 26) ou superior, com internet para o login |

## 4. Arquitetura MVVM

O app é dividido em três camadas. Cada camada só conversa com a camada vizinha.

```mermaid
flowchart LR
    subgraph View["VIEW (Compose)"]
        T1[Login / Cadastro]
        T2[PainelScreen]
        T3[PendenciaScreen]
        T4[CapacidadesScreen]
        T5[ListaScreen]
    end
    subgraph VM["VIEWMODEL"]
        V1[AuthViewModel]
        V2[PainelViewModel]
        V3[PendenciaViewModel]
        V4[CapacidadesViewModel]
        V5[ListaViewModel]
    end
    subgraph Model["MODEL"]
        R1[AuthRepository]
        R2[PendenciasRepository]
        FB[(Firebase Auth)]
        DB[(Room: pendencias, capacidades)]
    end
    T1 -- eventos --> V1
    T2 -- eventos --> V2
    T3 -- eventos --> V3
    T4 -- eventos --> V4
    T5 -- eventos --> V5
    V1 -. StateFlow .-> T1
    V2 -. StateFlow .-> T2
    V3 -. StateFlow .-> T3
    V4 -. StateFlow .-> T4
    V5 -. StateFlow .-> T5
    V1 --> R1 --> FB
    V2 & V3 & V4 & V5 --> R2 --> DB
```

### O papel de cada camada

| Camada | Responsabilidade | Neste projeto |
|---|---|---|
| **Model** | Os dados e as regras de acesso a eles. Não sabe que existe uma tela. | Entidades `Pendencia` e `Capacidade`, enums `Contexto`, `Prioridade` e `Status`, DAOs do Room e os repositórios `AuthRepository` e `PendenciasRepository` (que aplica o limite WIP antes de gravar). |
| **ViewModel** | Guarda o **estado** da tela, valida as entradas e chama os repositórios. Sobrevive à rotação da tela. | Cada ViewModel expõe um `StateFlow<XxxUiState>` com tudo o que a tela precisa desenhar. |
| **View** | Só desenha o estado e repassa os cliques ao ViewModel. Não tem regra de negócio. | Funções `@Composable` que leem o estado com `collectAsStateWithLifecycle()`. |

As regras puras (urgência, capacidade, indicadores e validação) ficam em `util/`, sem nenhuma dependência do Android, e são cobertas por testes de unidade.

### Fluxo de dados unidirecional (exemplo: cadastrar uma pendência)

```mermaid
sequenceDiagram
    actor U as Usuário
    participant V as PendenciaScreen
    participant VM as PendenciaViewModel
    participant R as PendenciasRepository
    participant DB as Room
    participant P as PainelViewModel
    U->>V: digita o título e escolhe "Urgências"
    V->>VM: selecionarContexto(URGENCIAS)
    VM-->>V: estado.ocupacao mostra 1/2 (ainda cabe)
    U->>V: toca em "Hoje", escolhe 18:00 e Salvar
    V->>VM: salvar()
    VM->>VM: valida título, contexto e prazo
    VM->>R: salvar(pendencia, original = null)
    R->>DB: COUNT(*) das ativas em Urgências
    DB-->>R: 1 (limite 2)
    R->>DB: INSERT INTO pendencias
    R-->>VM: ResultadoSalvar.Salvo
    VM-->>V: estado.concluido = true (volta ao painel)
    DB-->>P: Flow emite a nova lista
    P-->>U: card de Urgências passa para 2/2 e o contador de abertas sobe
```

Se o contexto estivesse lotado, o repositório devolveria `ResultadoSalvar.CapacidadeEsgotada` e nada seria gravado. A checagem é feita **no repositório**, e não só na tela, para valer em todos os caminhos: formulário e troca rápida de status na lista e no painel.

### Painel em tempo real

O painel **não precisa ser recarregado**. O `PainelViewModel` junta três fluxos com `combine`:

```kotlin
combine(repositorio.pendencias(userId), repositorio.limites(userId), relogio()) { pendencias, limites, agora ->
    PainelUiState(
        resumo = Indicadores.resumo(pendencias, agora),
        cargas = Indicadores.cargas(pendencias, limites, agora),
        ...
    )
}.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PainelUiState())
```

| Fluxo | Quando emite |
|---|---|
| `pendencias(userId)` | Sempre que a tabela `pendencias` muda (o DAO do Room devolve `Flow`). |
| `limites(userId)` | Sempre que o usuário salva novas capacidades. |
| `relogio()` | A cada 30 segundos, com a hora atual. É isso que faz uma pendência passar de verde para amarelo e de amarelo para vermelho **sem nenhuma ação do usuário**. |

### Estados da tela de cadastro

A `PendenciaScreen` decide o que mostrar só olhando o `PendenciaUiState`:

| Estado | O que aparece |
|---|---|
| `carregando = true` | Indicador de carregamento (edição, enquanto busca a pendência) |
| `erroTitulo`, `erroContexto`, `erroPrazo` | Mensagem em vermelho embaixo do campo |
| `avisoCapacidade != null` | Card de alerta: "Capacidade de Urgências esgotada (2 de 2 ativas)..." |
| `prazoMillis != null` | Prévia colorida do prazo: "Vence em 5 h" |
| `editando = true` | Título "Editar pendência" e botão de excluir na barra |
| `concluido = true` | Volta para a tela anterior |

### Injeção de dependência

O projeto usa injeção **manual**, sem bibliotecas. A classe `PendenciasApp` (que estende `Application`) cria o banco e os repositórios **uma única vez**. Cada ViewModel recebe o que precisa pelo construtor:

```kotlin
viewModel { PendenciaViewModel(app.pendenciasRepository, uid, id, contexto) }
```

### Navegação

| Rota | Tela | Argumentos |
|---|---|---|
| `login` | Login | |
| `cadastro` | Cadastro | |
| `painel` | Painel de carga e urgência (tela inicial após o login) | |
| `pendencia/{id}?contexto={contexto}` | Nova pendência (`id = 0`) ou edição | id (`Long`) e contexto opcional, já marcado ao tocar no **+** de um card |
| `lista` | Todas as pendências com filtros | |
| `capacidades` | Capacidade diária por contexto | |

Ao entrar, as telas de login e cadastro são removidas da pilha (`popUpTo`), então o botão Voltar não leva de volta ao login.

## 5. Estrutura de pastas

```
app/src/main/java/br/edu/iftm/pendenciasdiarias/
├── PendenciasApp.kt            # Application: cria banco e repositórios
├── MainActivity.kt             # Ponto de entrada; carrega o tema e a navegação
├── data/                       # camada MODEL
│   ├── model/                  # Pendencia, Capacidade (entidades) · Contexto, Prioridade, Status (enums)
│   ├── local/                  # AppDatabase, PendenciaDao, CapacidadeDao (Room)
│   └── repository/             # AuthRepository (Firebase), PendenciasRepository (Room + limite WIP)
├── ui/                         # camadas VIEW e VIEWMODEL
│   ├── auth/                   # AuthViewModel + telas de Login e Cadastro
│   ├── painel/                 # PainelViewModel + PainelScreen
│   ├── pendencia/              # PendenciaViewModel + PendenciaScreen (cadastro e edição)
│   ├── capacidades/            # CapacidadesViewModel + CapacidadesScreen
│   ├── lista/                  # ListaViewModel + ListaScreen (filtros)
│   ├── componentes/            # Ícones, card de pendência, seletor de status, barra de progresso
│   ├── navegacao/              # AppNavHost (rotas)
│   └── theme/                  # Cores, tema claro/escuro, cores de urgência e prioridade
└── util/                       # Regras puras (sem Android), testáveis
    ├── Urgencia.kt             # Verde, amarelo ou vermelho e o texto "Vence em 5 h"
    ├── RegrasCapacidade.kt     # Limite WIP: quando ocupa vaga e quando cabe
    ├── Indicadores.kt          # Carga por contexto, resumo global e ordem de atenção
    ├── ValidadorPendencia.kt   # Título e prazo
    ├── ValidadorCampos.kt      # E-mail e senha
    ├── Relogio.kt              # Flow que emite a hora atual a cada 30 s
    └── Formatador.kt           # Datas e horas no padrão brasileiro
```

### Ícones (SVG)

Os ícones do app são arquivos **SVG**, guardados em [`docs/icones/`](docs/icones). O Android não lê SVG diretamente. Por isso, cada um foi convertido para **Vector Drawable** (o formato vetorial do Android) em `app/src/main/res/drawable/ic_*.xml`. Os dois arquivos usam o mesmo desenho (`pathData`), então o ícone fica nítido em qualquer tamanho de tela.

| Ícone | Uso |
|---|---|
| `trabalho`, `casa`, `urgencia` | Um por contexto |
| `tarefa` | Logotipo das telas de autenticação |
| `prioridade` | Bandeira colorida da prioridade |
| `alerta` | Pendências atrasadas e capacidade esgotada |
| `calendario`, `relogio` | Escolha da data e da hora do prazo |
| `adicionar`, `remover`, `excluir`, `expandir` | Botões de ação e menu de status |
| `lista`, `capacidade`, `sair`, `voltar` | Barra superior |

Os desenhos vêm do Material Icons, do Google (licença Apache 2.0).

## 6. Persistência (Room)

```mermaid
erDiagram
    PENDENCIAS {
        Long id PK
        String userId
        String titulo
        String contexto
        String prioridade
        Long prazo
        String status
        Long criadaEm
        Long concluidaEm
    }
    CAPACIDADES {
        String userId PK
        String contexto PK
        Int limite
    }
```

Decisões tomadas:

- **Datas em milissegundos (`Long`)**: deixa simples comparar "prazo < agora" e contar as concluídas desde segunda-feira.
- **`concluidaEm`**: é preenchido pelo repositório quando o status vira Concluída e apagado se a pendência for reaberta. É ele que alimenta o indicador "concluídas na semana".
- **Enums gravados como texto**: o Room grava `Contexto`, `Prioridade` e `Status` pelo nome (`"URGENCIAS"`, `"ALTA"`...), o que deixa o banco legível.
- **`userId` em todas as tabelas**: cada conta vê só os próprios dados, mesmo que duas pessoas usem o mesmo aparelho.
- **Índice em `(userId, status)`**: deixa rápida a contagem de ativas usada pelo limite WIP.
- **`capacidades` com chave `(userId, contexto)`**: cada usuário tem um limite por contexto. Salvar de novo atualiza (`@Upsert`). Enquanto não houver linha salva, vale o limite padrão do contexto.
- **Esquema exportado**: o arquivo `app/schemas/.../1.json` registra a estrutura do banco para futuras migrações.

## 7. Regras de negócio

### Limite WIP (`RegrasCapacidade`)

Uma pendência **ativa** (Pendente ou Em andamento) ocupa uma vaga no seu contexto. Concluídas não ocupam vaga.

| Situação | Precisa de vaga nova? |
|---|---|
| Cadastrar pendência ativa | Sim |
| Cadastrar pendência já concluída | Não |
| Editar sem mudar o contexto (ex.: Pendente para Em andamento) | Não, ela já ocupa a vaga |
| Mudar de contexto | Sim, no contexto novo |
| Reabrir uma concluída | Sim |

Se precisar de vaga e o contexto estiver cheio (`ativas >= limite`), a gravação é bloqueada com a mensagem: *"Capacidade de Urgências esgotada (2 de 2 ativas). Conclua uma pendência desse contexto ou aumente o limite."*

| Contexto | Limite padrão | Faixa permitida |
|---|---|---|
| Estudos/Trabalho | 3 | 1 a 10 |
| Casa/Pessoal | 4 | 1 a 10 |
| Urgências | 2 | 1 a 10 |

Se o usuário reduzir um limite para menos do que já está ativo, nada é apagado: o contexto aparece lotado e novas pendências ficam bloqueadas até liberar espaço.

### Cor de urgência (`Urgencia.nivel`)

| Situação | Cor | Texto no card |
|---|---|---|
| Faltam mais de 24 horas | Verde | "Vence em 3 dias" |
| Faltam 24 horas ou menos | Amarelo | "Vence em 5 h" |
| O prazo já passou | Vermelho | "Atrasada há 2 h" |
| Concluída | Cinza (título riscado) | |

O card de cada contexto no painel usa a cor da **pendência mais urgente** dele: basta uma atrasada para o card ficar vermelho.

### Indicadores (`Indicadores`)

| Indicador | Cálculo |
|---|---|
| Progresso do contexto | concluídas do contexto / total registrado no contexto |
| Abertas | pendências com status Pendente ou Em andamento |
| Concluídas na semana | concluídas com `concluidaEm` a partir de segunda-feira, 00:00 |
| Taxa de resolução | concluídas / total registrado x 100, arredondado |

Exemplo: 8 pendências registradas, 2 concluídas: taxa de resolução = 2 / 8 = **25%**.

### Ordem das listas (`Indicadores.ordemDeAtencao`)

1. Ativas antes das concluídas.
2. Entre as ativas, a de prazo mais próximo primeiro (as atrasadas ficam no topo).
3. No mesmo prazo, a de maior prioridade primeiro.
4. As concluídas aparecem no fim, da mais recente para a mais antiga.

### Validação dos campos

| Campo | Regra | Exemplo de mensagem |
|---|---|---|
| Título | obrigatório; de 3 a 60 caracteres (sem contar espaços nas pontas); ao menos uma letra | "Informe o título da pendência." |
| Contexto | obrigatório | "Escolha um contexto." |
| Prioridade | sempre uma das três (Média vem marcada) | |
| Prazo | obrigatório; não pode estar no passado nem a mais de 2 anos | "O prazo não pode estar no passado." |
| E-mail e senha | formato de e-mail; senha com 6+ caracteres; confirmação igual | "As senhas não conferem." |

A proteção acontece em duas etapas:

1. **Ao digitar**: o título é cortado em 60 caracteres e o calendário nem deixa tocar em dias passados.
2. **Ao salvar**: o `ValidadorPendencia` confere tudo de novo e mostra a mensagem embaixo do campo.

Na edição, uma pendência que já venceu pode ser alterada (por exemplo, para marcar como concluída) sem trocar o prazo. Só não se aceita um **novo** prazo no passado.

## 8. Como executar

### Pré-requisitos
- Android Studio (versão recente) com o Android SDK 37
- Um emulador ou celular com Android 8.0+ e acesso à internet

### Passo a passo

1. **Clone o repositório**
   ```bash
   git clone https://github.com/gustavognm/PendenciasDiarias.git
   ```
2. **Configure o Firebase** (necessário para o login funcionar):
   1. Acesse o [Console do Firebase](https://console.firebase.google.com/) e crie um projeto.
   2. Clique em **Adicionar app → Android** e informe o pacote `br.edu.iftm.pendenciasdiarias`.
   3. Baixe o arquivo **`google-services.json`** e coloque-o na pasta **`app/`**, substituindo o arquivo do repositório.
   4. No menu **Authentication → Método de login**, ative **E-mail/senha**.
3. **Abra o projeto no Android Studio**, espere o Gradle sincronizar e clique em **Run**.

Para gerar o APK pela linha de comando:

```bash
./gradlew assembleDebug
# APK gerado em app/build/outputs/apk/debug/app-debug.apk
```

## 9. Testes

Os testes de unidade cobrem as regras de negócio que não dependem do Android: níveis de urgência e textos de prazo, regras do limite WIP, indicadores do painel, ordem das listas e validação dos campos.

```bash
./gradlew testDebugUnitTest
```

Resultado: **41 testes, 0 falhas** (`UrgenciaTest`, `CapacidadeEIndicadoresTest` e `ValidadorTest`).

## 10. Autor

**Gustavo Nunes Melo**, IFTM Campus Patrocínio · Programação para Dispositivos Móveis
