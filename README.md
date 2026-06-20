# hytale-mod-template

Template pessoal para criação de mods do [Hytale](https://hytale.com), construído sobre o
template oficial de modding com convenções, estrutura escalável e exemplos de uso da API do
servidor (`com.hypixel.hytale.server.core`).

Use o botão **"Use this template"** no GitHub para criar um repositório novo a partir deste
ponto de partida. O mod de exemplo incluído (`ModTest`) demonstra os padrões principais que
você vai adaptar para o seu próprio mod.

## Features

- **`/welcome`** — abre uma página customizada com painel azul-marinho, saudação personalizada
  e botão de fechar (estilo do design system do Hytale).
- **`/terms`** — abre uma tela de aceite de termos com texto rolável, checkbox de confirmação
  e botões "Aceitar"/"Recusar" habilitados condicionalmente.
- **Mensagem de boas-vindas opcional** — quando habilitada no `config.json`, envia uma mensagem
  no chat para cada player que entra no servidor.

## Estrutura do projeto

```text
src/main/java/dev/nazin/
  ModTest.java              # Plugin principal (entry point)
  commands/                 # Comandos /xyz (AbstractCommand)
  config/                   # Configurações persistentes (Codec)
  data/                     # Componentes ECS customizados (Component<EntityStore>)
  listeners/                # Handlers de eventos (PlayerReadyEvent, etc.)
  pages/                    # Telas customizadas (CustomUIPage)
  systems/                  # Sistemas tick / lógica de mundo
  util/                     # Utilitários reutilizáveis

src/main/resources/
  manifest.json             # Gerado pelo Hytale Gradle Plugin
  Common/UI/Custom/Pages/   # Arquivos .ui das telas customizadas
```

Pastas `data/`, `systems/`, `util/` estão preparadas (com `.gitkeep`) para crescer conforme
o mod evolui.

## Pré-requisitos

- **Java 25** — recomendado JetBrains Runtime para hot-reload completo
- **Gradle** — usa o wrapper incluído (`gradle.bat` no Windows, `./gradlew` no resto)
- **Hytale** instalado e autenticado (necessário para baixar os assets na primeira execução)

Verifique seu setup:

```bash
gradle.bat hytaleJvmDoctor
```

## Fluxo de desenvolvimento

### Primeira execução

```bash
gradle.bat setupHytaleDev
gradle.bat runServer
```

A primeira execução baixa ~1.5 GB de assets do Hytale e exige autenticação OAuth.

### Loop de desenvolvimento

```bash
# inicia o servidor com debug e hot-swap habilitados (uma vez)
gradle.bat runServer -Ddebug=true -Dhotswap=true

# editar código Java ou .ui
# recompilar (no IntelliJ: Ctrl+Shift+F9)
# reconectar no jogo e testar
```

Mudanças em corpos de método refletem sem reiniciar o servidor. Reinicie quando:

- Adicionar/remover registros no `setup()`
- Adicionar campos novos em classes
- Registrar novos componentes ECS

### Build de release

```bash
gradle.bat build
```

Saída em `build/libs/ModTest-<versao>.jar`.

## Configuração

Após o primeiro `runServer`, o arquivo `run/config/<plugin>/config.json` é criado:

```json
{
  "EnableWelcomeMessage": false
}
```

Edite e reinicie o servidor para aplicar.

## Adicionando uma tela customizada

1. Crie o layout em `src/main/resources/Common/UI/Custom/Pages/<NomePage>.ui`
   - Sintaxe documentada nos arquivos extraíveis de `Assets.zip` (referência viva)
   - **Não importe `$C = "../Common.ui"`** — esse import falha em asset packs de mod;
     use cores e estilos inline.
2. Crie a classe Java em `dev/nazin/pages/<NomePage>.java`:
   - `extends BasicCustomUIPage` para telas estáticas
   - `extends InteractiveCustomUIPage<T>` para telas com eventos (botão, checkbox, etc.)
3. Crie um comando em `dev/nazin/commands/` que faz:
   ```java
   world.execute(() -> {
       player.getPageManager().openCustomPage(ref, store, new MinhaTela(playerRef));
   });
   ```
4. Registre o comando no `ModTest.setup()`.

## Lições aprendidas

- Toda operação no ECS (ler/escrever componentes, abrir páginas, mexer em entidades)
  deve rodar dentro de `world.execute(() -> ...)`. Comandos rodam no `ForkJoinPool`,
  mas mexer no ECS exige a `WorldThread`.
- Em `.ui`, texto literal **precisa de aspas duplas**: `Text: "Hello"`.
- `CheckBox` raw com ID custom não resolve `.Value`. Sempre envolva em `Group` wrapper
  com o `CheckBox` interno tendo ID `#CheckBox`.
- Eventos de UI chegam com tipos específicos: `Codec.BOOLEAN` para checkbox,
  `Codec.STRING` para text field, etc. — usar o codec errado faz o evento sumir
  silenciosamente.
- Erros de parse em `.ui` quebram a inicialização do servidor inteiro. Salve mudanças
  pequenas e teste incrementalmente.

## Recursos

- [Hytale Modding Docs](https://hytalemodding.dev)
- [Hytale Modding Discord](https://discord.gg/hytalemodding)
- [Hytale Gradle Plugin](https://github.com/AzureDoom/Hytale-Gradle-Plugin)

## Licença

MIT — veja `gradle.properties` (`mod_license`).
