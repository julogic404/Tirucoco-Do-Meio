# Como contribuir

Obrigado por querer ajudar com o **Tirucocô do Meio · Poop Outta Middle**! Este guia explica como relatar problemas, propor ideias e enviar código.

Ao participar, concorda em seguir o nosso [Código de Conduta](CODE_OF_CONDUCT.md). Problemas de segurança **não** se relatam em issues públicas: veja o [SECURITY.md](SECURITY.md).

## Relatar um erro

Antes de abrir uma issue, veja se já existe uma igual. Se não existir, inclua:

1. O que fez, o que esperava e o que aconteceu.
2. A versão da app (Sobre → Verificar atualizações mostra-a) e a versão do Android.
3. O modelo do telemóvel e, se o erro for no modo a dois, o dos dois telemóveis (Bluetooth ou Wi-Fi Direct).
4. Capturas de ecrã ou um vídeo curto, se ajudarem.

## Propor uma ideia

Abra uma issue a descrever o problema que quer resolver, antes de escrever código. Assim evita-se trabalho que não encaixa no jogo.

## Preparar o ambiente

- Android Studio recente, com **JDK 17**.
- Android SDK: `compileSdk 36`, `targetSdk 34`, `minSdk 21`.
- Compilar uma versão de teste: `./gradlew assembleDebug`
- Os **ficheiros de imagem e áudio** (fundos, estilos de peças, `logo_home`, sons) podem não estar no repositório. Peça-os na issue se precisar deles para compilar.
- Releases assinados: veja o [`RELEASE.md`](RELEASE.md). **Nunca** envie a keystore, palavras-passe ou segredos para o repositório.

## Regras do código

### Nomes em português

Todo o projeto está em português. Siga os prefixos já usados (a tabela completa está em [`MAPEAMENTO.md`](MAPEAMENTO.md)):

| Tipo | Padrão | Exemplo |
|---|---|---|
| Ecrã (Activity) | `Atividade…` | `AtividadeJogo` |
| Janela (Dialog) | `Dialog…` | `DialogSobre` |
| Lógica de serviço | `Gestor…` | `GestorPreferencias` |
| Adaptador de lista | `Adaptador…` | `AdaptadorConquistas` |
| Layout | `atividade_…`, `dialog_…`, `item_…` | `dialog_sobre.xml` |
| Drawable | nome em português | `fundo_cartao.xml`, `ic_trofeu.xml` |
| Id de view | prefixo do tipo + nome | `btnRepositorio`, `txtVez` |

Mantenha em inglês só o que o Android ou o Kotlin exigem (`onCreate`, `savedInstanceState`, `text`, `title`, etc.). O nome do pacote (`com.julogic.tirucoco`) não muda.

### O que não renomear

- **Chaves das SharedPreferences** e os **campos do JSON de atualização** (`apk_url`, `sha256`, `min_supported`). Mudá-los apaga o progresso guardado ou parte as atualizações.
- Os nomes dos **ficheiros de imagem e de áudio** (`skin_*`, `board_*`, `background_*`, `R.raw.*`).

### Cabeçalho de licença

Todo o ficheiro novo de código, recursos XML ou configuração leva o cabeçalho Apache 2.0 com o crédito, igual ao dos ficheiros existentes:

```kotlin
/*
 * Copyright 2026 JuLogic 404
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * ...
 * Tirucocô do Meio · Poop Outta Middle
 * Criado por JuLogic 404 · https://github.com/julogic404
 */
```

Copie-o de qualquer ficheiro `.kt` existente. Em XML use `<!-- … -->` e em YAML, Gradle e `.pro` use comentários de linha.

### Textos e idiomas

- Textos visíveis ficam em `res/values/textos.xml` (português) e `res/values-en/textos.xml` (inglês). Ao acrescentar uma chave, acrescente-a nos dois.
- No código, os textos curtos usam `Visual.t("português", "english")`.
- Não escreva textos soltos em layouts. Use `@string/…`.

### Estilo

- Kotlin com as convenções oficiais: 4 espaços, `camelCase` para funções e variáveis, `PascalCase` para classes.
- Funções pequenas e com um objetivo. Comentários em português, a explicar o porquê e não o quê.
- Sem bibliotecas novas sem discutir primeiro na issue: a app é pequena de propósito.

## Testar antes de enviar

Não há suite de testes automáticos, por isso confirme à mão, no mínimo:

1. Uma partida completa contra o computador, em dois níveis de dificuldade.
2. Que **quem ganha começa a partida seguinte** (contra o computador e a dois).
3. Mudar o idioma PT ↔ EN nas Definições e reabrir a app.
4. **Sobre → Verificar atualizações** (com e sem internet).
5. Se mexeu no modo online, uma partida entre dois telemóveis.

Teste, se puder, num Android 13 ou superior e noutro mais antigo.

## Enviar um pull request

1. Faça *fork* e crie um ramo a partir do principal: `git checkout -b corrige-splash`.
2. Faça commits pequenos, com mensagens no imperativo e em português (`Corrige a splash com animações desligadas`).
3. Atualize o [`CHANGELOG.md`](CHANGELOG.md), na secção **Não lançado**, e o `README` se mudar algo visível.
4. Abra o pull request a explicar **o que muda, porquê, e como testou**. Ligue-o à issue com `Fecha #123`.
5. Responda aos comentários da revisão. Pedidos de alteração são normais e fazem parte do processo.

## Licença das contribuições

Ao enviar código, aceita que ele fica sob a licença [Apache 2.0](LICENSE) do projeto, nos termos da secção 5 dessa licença.
